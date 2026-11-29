package com.vingame.glswing;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.*;
import java.util.*;
import java.util.jar.*;
import java.net.URLClassLoader;
import java.lang.reflect.InvocationTargetException;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
class BuildArtifactValidationTest {
 @TempDir static Path compiled;
 @TempDir Path fixture;
 static URLClassLoader loader;static Class<?> verifier;
 @BeforeAll static void compileGate()throws Exception{
  assertEquals(0,ToolProvider.getSystemJavaCompiler().run(null,null,null,"-d",compiled.toString(),"../scripts/VerifyJar.java"));
  loader=new URLClassLoader(new java.net.URL[]{compiled.toUri().toURL()},null);verifier=loader.loadClass("VerifyJar");
 }
 @AfterAll static void closeGate()throws Exception{loader.close();}
 private void check(Map<String,byte[]> contents,String... required)throws Exception{
  Path sources=Files.createDirectories(fixture.resolve("source/demo")),output=Files.createDirectories(fixture.resolve("output/demo"));
  Files.writeString(sources.resolve("Example.java"),"package demo; public class Example {}");
  Files.write(output.resolve("Example.class"),new byte[]{1,2,3});
  Files.writeString(output.getParent().resolve("theme.txt"),"theme");
  var jar=fixture.resolve("artifact.jar");try(var zip=new JarOutputStream(Files.newOutputStream(jar))){
   for(var entry:contents.entrySet()){zip.putNextEntry(new JarEntry(entry.getKey()));zip.write(entry.getValue());zip.closeEntry();}
  }
  var args=new ArrayList<>(List.of(jar.toString(),output.getParent().toString(),sources.getParent().toString()));args.addAll(List.of(required));
  try{verifier.getMethod("main",String[].class).invoke(null,(Object)args.toArray(String[]::new));}
  catch(InvocationTargetException e){throw (Exception)e.getCause();}
 }
 private Map<String,byte[]> valid(){return Map.of("demo/Example.class",new byte[]{1,2,3},"theme.txt","theme".getBytes(java.nio.charset.StandardCharsets.UTF_8));}
 @Test void acceptsCompleteClassesAndResources()throws Exception{check(valid(),"demo/Example.class","theme.txt");}
 @Test void rejectsMetadataOnlyJar(){var error=assertThrows(java.io.IOException.class,()->check(Map.of("META-INF/maven/pom.properties",new byte[]{1})));assertTrue(error.getMessage().contains("Missing compiled source"));}
 @Test void rejectsChangedClass(){var entries=new HashMap<>(valid());entries.put("demo/Example.class",new byte[]{9});assertTrue(assertThrows(java.io.IOException.class,()->check(entries)).getMessage().contains("Stale or corrupt"));}
 @Test void rejectsMissingResource(){assertTrue(assertThrows(java.io.IOException.class,()->check(Map.of("demo/Example.class",new byte[]{1,2,3}))).getMessage().contains("theme.txt"));}
 @Test void rejectsMissingGeneratedEntry(){assertTrue(assertThrows(java.io.IOException.class,()->check(valid(),"demo/Generated.class")).getMessage().contains("Missing required entry"));}
}
