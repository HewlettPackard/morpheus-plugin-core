package com.morpheusdata.core

import spock.lang.Specification

import javax.tools.JavaCompiler
import javax.tools.ToolProvider
import java.util.jar.Attributes
import java.util.jar.JarEntry
import java.util.jar.JarOutputStream
import java.util.jar.Manifest

class PluginDescriptorReaderSpec extends Specification {
	private List<File> compileToDir(File sourceDir, Map<String, String> sourcesByClassName) {
		List<String> sourceFilePaths = sourcesByClassName.collect { className, source ->
			File sourceFile = new File(sourceDir, className.replace('.', '/') + ".java")
			sourceFile.parentFile.mkdirs()
			sourceFile.text = source
			return sourceFile.absolutePath
		}
		JavaCompiler compiler = ToolProvider.getSystemJavaCompiler()
		List<String> args = ["-d", sourceDir.absolutePath] + sourceFilePaths
		compiler.run(null, null, null, *args)
		return sourcesByClassName.keySet().collect { className -> new File(sourceDir, className.replace('.', '/') + ".class") }
	}

	private File jarWithPluginClass(boolean extendsCentralBase) {
		File workDir = File.createTempFile("plugin-classes", "")
		workDir.delete()
		workDir.mkdirs()

		List<File> classFiles
		if (extendsCentralBase) {
			classFiles = compileToDir(workDir, [
				"com.morpheus.central.plugin.core.Plugin": "package com.morpheus.central.plugin.core; public class Plugin {}",
				"com.example.MyCentralPlugin"             : "package com.example; public class MyCentralPlugin extends com.morpheus.central.plugin.core.Plugin {}"
			])
		} else {
			classFiles = compileToDir(workDir, [
				"com.example.MyPlugin": "package com.example; public class MyPlugin {}"
			])
		}

		File jar = File.createTempFile("plugin", ".jar")
		jar.deleteOnExit()
		Manifest manifest = new Manifest()
		manifest.mainAttributes.put(Attributes.Name.MANIFEST_VERSION, "1.0")
		manifest.mainAttributes.putValue("Plugin-Class", extendsCentralBase ? "com.example.MyCentralPlugin" : "com.example.MyPlugin")
		manifest.mainAttributes.putValue("Plugin-Version", "1.0.0")
		manifest.mainAttributes.putValue("Morpheus-Code", "testPlugin")

		new JarOutputStream(new FileOutputStream(jar), manifest).withCloseable { JarOutputStream jarOut ->
			classFiles.each { File classFile ->
				String entryName = workDir.toPath().relativize(classFile.toPath()).toString()
				jarOut.putNextEntry(new JarEntry(entryName))
				jarOut.write(classFile.bytes)
				jarOut.closeEntry()
			}
		}
		return jar
	}

	void "read rejects a plugin class that extends the Morpheus Central plugin base class"() {
		given:
		File jar = jarWithPluginClass(true)

		when:
		PluginDescriptorReader.read(jar)

		then:
		def e = thrown(PluginDescriptorException)
		e.message == "This is a Morpheus Central Plugin and is not compatible with Morpheus"
	}

	void "read accepts a plugin class that does not extend the Morpheus Central plugin base class"() {
		given:
		File jar = jarWithPluginClass(false)

		when:
		PluginDescriptor descriptor = PluginDescriptorReader.read(jar)

		then:
		descriptor.pluginClass == "com.example.MyPlugin"
	}
}
