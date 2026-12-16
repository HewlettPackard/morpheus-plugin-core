/*
 *  Copyright 2024 Morpheus Data, LLC.
 *
 * Licensed under the PLUGIN CORE SOURCE LICENSE (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://raw.githubusercontent.com/gomorpheus/morpheus-plugin-core/v1.0.x/LICENSE
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.morpheusdata.core;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.morpheusdata.core.util.PluginVersion;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;

import java.io.DataInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.jar.Attributes;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.Manifest;

final class PluginDescriptorReader {

	private static final String LEGACY_YAML_PATH = "plugin.yml";
	private static final String LEGACY_PROPERTIES_PATH = "META-INF/morpheus.properties";
	private static final Set<String> REQUIRED_PLUGIN_FIELDS = Set.of("code", "minVersion", "maxVersion");
	private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
	// Morpheus Central plugins are built against a separate SDK and are not compatible with this appliance.
	private static final String CENTRAL_PLUGIN_SUPERCLASS = "com/morpheus/central/plugin/core/Plugin";

	private PluginDescriptorReader() {
	}

	static PluginDescriptor read(File jarFile) throws IOException, PluginDescriptorException {
		if (jarFile == null || !jarFile.isFile()) {
			throw new PluginDescriptorException("Plugin JAR does not exist: " + jarFile);
		}

		try (JarFile jar = new JarFile(jarFile)) {
			Manifest manifest = jar.getManifest();
			Map<String, Object> manifestValues = readManifest(manifest);
			JarEntry yamlEntry = jar.getJarEntry(LEGACY_YAML_PATH);
			if (yamlEntry != null) {
				Map<String, Object> descriptor = readYaml(jar, yamlEntry, LEGACY_YAML_PATH);
				requireLegacyPluginClass(descriptor, LEGACY_YAML_PATH, "field");
				rejectRequiredPluginsOutsideManifest(descriptor, LEGACY_YAML_PATH);
				fillMissingLegacyValues(descriptor, manifestValues);
				return buildDescriptor(jar, descriptor, LEGACY_YAML_PATH);
			}

			JarEntry propertiesEntry = jar.getJarEntry(LEGACY_PROPERTIES_PATH);
			if (propertiesEntry != null) {
				Map<String, Object> descriptor = readProperties(jar, propertiesEntry);
				requireLegacyPluginClass(descriptor, LEGACY_PROPERTIES_PATH, "property");
				fillMissingLegacyValues(descriptor, manifestValues);
				return buildDescriptor(jar, descriptor, LEGACY_PROPERTIES_PATH);
			}

			if (manifest != null) {
				if (isBlank(stringValue(manifestValues.get("pluginClass")))) {
					throw new PluginDescriptorException("META-INF/MANIFEST.MF is missing required Plugin-Class or pluginClass attribute");
				}
				return buildDescriptor(jar, manifestValues, "META-INF/MANIFEST.MF");
			}

			throw new PluginDescriptorException(
				"No plugin descriptor found (plugin.yml, META-INF/morpheus.properties, or META-INF/MANIFEST.MF)");
		}
	}

	private static Map<String, Object> readYaml(JarFile jar, JarEntry entry, String source) throws IOException, PluginDescriptorException {
		LoaderOptions loaderOptions = new LoaderOptions();
		loaderOptions.setAllowDuplicateKeys(false);
		Yaml yaml = new Yaml(new SafeConstructor(loaderOptions));
		try (InputStream input = jar.getInputStream(entry)) {
			Object value = yaml.load(input);
			if (value == null) {
				throw new PluginDescriptorException(source + " is empty");
			}
			if (!(value instanceof Map)) {
				throw new PluginDescriptorException(source + " must contain a YAML object");
			}
			Map<String, Object> descriptor = new HashMap<>();
			((Map<?, ?>) value).forEach((key, mapValue) -> descriptor.put(String.valueOf(key), mapValue));
			return descriptor;
		} catch (PluginDescriptorException e) {
			throw e;
		} catch (RuntimeException e) {
			throw new PluginDescriptorException("Unable to parse " + source + ": " + e.getMessage(), e);
		}
	}

	private static Map<String, Object> readProperties(JarFile jar, JarEntry entry) throws IOException {
		Properties properties = new Properties();
		try (InputStream input = jar.getInputStream(entry)) {
			properties.load(input);
		}
		Map<String, Object> descriptor = new HashMap<>();
		if (properties.containsKey("pluginClass")) {
			descriptor.put("pluginClass", properties.getProperty("pluginClass"));
		}
		descriptor.put("code", properties.getProperty("code"));
		descriptor.put("version", firstNonBlank(properties.getProperty("pluginVersion"), properties.getProperty("version")));
		return descriptor;
	}

	private static Map<String, Object> readManifest(Manifest manifest) throws PluginDescriptorException {
		Map<String, Object> descriptor = new HashMap<>();
		if (manifest == null) {
			return descriptor;
		}
		Attributes attributes = manifest.getMainAttributes();
		descriptor.put("pluginClass", getAttributeIgnoreCase(attributes, "Plugin-Class", "pluginClass"));
		descriptor.put("code", getAttributeIgnoreCase(attributes, "Morpheus-Code"));
		descriptor.put("version", getAttributeIgnoreCase(attributes, "Plugin-Version"));
		String requiredPluginsJson = getAttributeIgnoreCase(attributes, PluginDescriptor.REQUIRED_PLUGINS_ATTRIBUTE);
		if (!isBlank(requiredPluginsJson)) {
			try {
				descriptor.put("requiredPlugins", OBJECT_MAPPER.readValue(requiredPluginsJson, Object.class));
			} catch (IOException e) {
				throw new PluginDescriptorException("Unable to parse META-INF/MANIFEST.MF " +
					PluginDescriptor.REQUIRED_PLUGINS_ATTRIBUTE + " JSON: " + e.getMessage(), e);
			}
		}
		return descriptor;
	}

	private static String getAttributeIgnoreCase(Attributes attributes, String... names) {
		for (String name : names) {
			String value = attributes.getValue(name);
			if (!isBlank(value)) {
				return value;
			}
		}
		for (Map.Entry<Object, Object> entry : attributes.entrySet()) {
			for (String name : names) {
				if (entry.getKey().toString().equalsIgnoreCase(name)) {
					return stringValue(entry.getValue());
				}
			}
		}
		return null;
	}

	private static void fillMissingLegacyValues(Map<String, Object> descriptor, Map<String, Object> manifestValues) {
		if (isBlank(stringValue(descriptor.get("code")))) {
			descriptor.put("code", manifestValues.get("code"));
		}
		if (isBlank(stringValue(descriptor.get("version")))) {
			descriptor.put("version", manifestValues.get("version"));
		}
		if (manifestValues.containsKey("requiredPlugins")) {
			descriptor.put("requiredPlugins", manifestValues.get("requiredPlugins"));
		}
	}

	private static void rejectRequiredPluginsOutsideManifest(Map<String, Object> descriptor, String source)
		throws PluginDescriptorException {
		if (descriptor.containsKey("requiredPlugins")) {
			throw new PluginDescriptorException(source + " must declare required plugins in META-INF/MANIFEST.MF attribute '" +
				PluginDescriptor.REQUIRED_PLUGINS_ATTRIBUTE + "'");
		}
	}

	private static void requireLegacyPluginClass(Map<String, Object> descriptor, String source, String fieldType) throws PluginDescriptorException {
		if (!descriptor.containsKey("pluginClass")) {
			throw new PluginDescriptorException(source + " is missing required 'pluginClass' " + fieldType);
		}
		if (isBlank(stringValue(descriptor.get("pluginClass")))) {
			throw new PluginDescriptorException(source + " 'pluginClass' " + fieldType + " is empty");
		}
	}

	private static PluginDescriptor buildDescriptor(JarFile jar, Map<String, Object> values, String source) throws IOException, PluginDescriptorException {
		String pluginClass = requiredString(values.get("pluginClass"), "pluginClass", source);
		String code = optionalString(values.get("code"));
		String version = optionalString(values.get("version"));
		List<RequiredPlugin> requiredPlugins = parseRequiredPlugins(values.get("requiredPlugins"), code, source);
		if (values.containsKey("requiredPlugins")) {
			if (code == null) {
				throw new PluginDescriptorException("META-INF/MANIFEST.MF declares " +
					PluginDescriptor.REQUIRED_PLUGINS_ATTRIBUTE + " but is missing required Morpheus-Code attribute");
			}
			if (version == null) {
				throw new PluginDescriptorException("META-INF/MANIFEST.MF declares " +
					PluginDescriptor.REQUIRED_PLUGINS_ATTRIBUTE + " but is missing required Plugin-Version attribute");
			}
		}
		rejectCentralPlugin(jar, pluginClass);
		return new PluginDescriptor(PluginDescriptor.CURRENT_SCHEMA_VERSION, pluginClass, code, version, requiredPlugins);
	}

	// Morpheus Central plugins are loaded by a different host and SDK; detect them by walking the plugin class's
	// superclass chain within the jar (without loading/initializing it) so we can reject them with a clear message
	// instead of a ClassNotFoundException once Morpheus tries to load the SDK base class it's missing.
	private static void rejectCentralPlugin(JarFile jar, String pluginClass) throws IOException, PluginDescriptorException {
		String currentClassName = pluginClass.replace('.', '/');
		Set<String> visited = new HashSet<>();
		while (currentClassName != null && visited.add(currentClassName)) {
			if (currentClassName.equals(CENTRAL_PLUGIN_SUPERCLASS)) {
				throw new CentralPluginNotSupportedException("This is a Morpheus Central Plugin and is not compatible with Morpheus");
			}
			if (currentClassName.equals("java/lang/Object")) {
				return;
			}

			JarEntry classEntry = jar.getJarEntry(currentClassName + ".class");
			if (classEntry == null) {
				return;
			}
			try (InputStream classInput = jar.getInputStream(classEntry)) {
				currentClassName = readSuperclassName(classInput);
			}
		}
	}

	private static String readSuperclassName(InputStream classInput) throws IOException {
		DataInputStream data = new DataInputStream(classInput);
		if (data.readInt() != 0xCAFEBABE) {
			throw new IOException("Not a valid Java class file");
		}
		data.readUnsignedShort(); // minor version
		data.readUnsignedShort(); // major version
		int constantPoolCount = data.readUnsignedShort();
		String[] utf8Values = new String[constantPoolCount];
		int[] classNameIndexes = new int[constantPoolCount];
		for (int i = 1; i < constantPoolCount; i++) {
			int tag = data.readUnsignedByte();
			switch (tag) {
				case 1: // Utf8
					utf8Values[i] = data.readUTF();
					break;
				case 7: // Class
					classNameIndexes[i] = data.readUnsignedShort();
					break;
				case 8: // String
				case 16: // MethodType
				case 19: // Module
				case 20: // Package
					data.readUnsignedShort();
					break;
				case 15: // MethodHandle
					data.readUnsignedByte();
					data.readUnsignedShort();
					break;
				case 3: // Integer
				case 4: // Float
				case 9: // Fieldref
				case 10: // Methodref
				case 11: // InterfaceMethodref
				case 12: // NameAndType
				case 17: // Dynamic
				case 18: // InvokeDynamic
					data.readInt();
					break;
				case 5: // Long
				case 6: // Double
					data.readLong();
					i++; // long/double constants occupy two constant pool entries
					break;
				default:
					throw new IOException("Unsupported constant pool tag " + tag);
			}
		}
		data.readUnsignedShort(); // access_flags
		data.readUnsignedShort(); // this_class
		int superClassIndex = data.readUnsignedShort();
		if (superClassIndex == 0) {
			return null;
		}
		return utf8Values[classNameIndexes[superClassIndex]];
	}

	private static List<RequiredPlugin> parseRequiredPlugins(Object value, String pluginCode, String source) throws PluginDescriptorException {
		List<RequiredPlugin> requiredPlugins = new ArrayList<>();
		if (value == null) {
			return requiredPlugins;
		}
		if (!(value instanceof Iterable)) {
			throw new PluginDescriptorException("META-INF/MANIFEST.MF " + PluginDescriptor.REQUIRED_PLUGINS_ATTRIBUTE +
				" must contain a JSON array");
		}

		Set<String> requiredPluginCodes = new HashSet<>();
		int index = 0;
		for (Object item : (Iterable<?>) value) {
			if (!(item instanceof Map)) {
				throw new PluginDescriptorException("META-INF/MANIFEST.MF " +
					PluginDescriptor.REQUIRED_PLUGINS_ATTRIBUTE + " entry at index " + index + " must be a JSON object");
			}
			Map<?, ?> requiredPluginValues = (Map<?, ?>) item;
			String code = requiredString(requiredPluginValues.get("code"),
				PluginDescriptor.REQUIRED_PLUGINS_ATTRIBUTE + "[" + index + "].code", "META-INF/MANIFEST.MF");
			if (!requiredPluginCodes.add(code)) {
				throw new PluginDescriptorException("META-INF/MANIFEST.MF " +
					PluginDescriptor.REQUIRED_PLUGINS_ATTRIBUTE + " declares duplicate required plugin '" + code + "'");
			}
			if (!isBlank(pluginCode) && pluginCode.equals(code)) {
				throw new PluginDescriptorException("Plugin '" + pluginCode + "' cannot require itself");
			}

			String minVersion = null;
			String maxVersion = null;
			if (requiredPluginValues.containsKey("version") || requiredPluginValues.containsKey("min") ||
				requiredPluginValues.containsKey("max")) {
				throw new PluginDescriptorException("META-INF/MANIFEST.MF required plugin '" + code +
					"' must use version fields 'minVersion' and 'maxVersion'");
			}
			for (Object field : requiredPluginValues.keySet()) {
				if (!REQUIRED_PLUGIN_FIELDS.contains(String.valueOf(field))) {
					throw new PluginDescriptorException("META-INF/MANIFEST.MF required plugin '" + code +
						"' contains unsupported field '" + field + "'");
				}
			}
			minVersion = optionalString(requiredPluginValues.get("minVersion"));
			maxVersion = optionalString(requiredPluginValues.get("maxVersion"));
			validateVersionBound(minVersion, "minVersion", code, "META-INF/MANIFEST.MF");
			validateVersionBound(maxVersion, "maxVersion", code, "META-INF/MANIFEST.MF");
			if (minVersion != null && maxVersion != null &&
				PluginVersion.compare(minVersion, maxVersion) >= 0) {
				throw new PluginDescriptorException("META-INF/MANIFEST.MF required plugin '" + code +
					"' must have minVersion lower than maxVersion");
			}
			requiredPlugins.add(new RequiredPlugin(code, minVersion, maxVersion));
			index++;
		}
		return requiredPlugins;
	}

	private static void validateVersionBound(String version, String field, String code, String source) throws PluginDescriptorException {
		if (version != null && !PluginVersion.isValid(version)) {
			throw new PluginDescriptorException(source + " required plugin '" + code + "' " + field +
				" must be a dotted numeric version with an optional dot- or hyphen-separated qualifier");
		}
	}

	private static String requiredString(Object value, String field, String source) throws PluginDescriptorException {
		String string = optionalString(value);
		if (string == null) {
			throw new PluginDescriptorException(source + " is missing required '" + field + "' field");
		}
		return string;
	}

	private static String optionalString(Object value) {
		String string = stringValue(value);
		return isBlank(string) ? null : string.trim();
	}

	private static String stringValue(Object value) {
		return value == null ? null : String.valueOf(value);
	}

	private static String firstNonBlank(String first, String second) {
		return !isBlank(first) ? first : second;
	}

	private static boolean isBlank(String value) {
		return value == null || value.trim().isEmpty();
	}
}
