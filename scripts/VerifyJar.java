import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.jar.JarFile;

/** Package-phase gate, independent of the artifact being checked. Run with Java source-file mode. */
public final class VerifyJar {
    public static void main(String[] args) throws Exception {
        if(args.length<3) throw new IllegalArgumentException("Usage: VerifyJar.java jar classes source-root [required-entry ...]");
        verify(Path.of(args[0]),Path.of(args[1]),Path.of(args[2]),Arrays.asList(args).subList(3,args.length));
    }
    static void verify(Path artifact,Path output,Path sources,List<String> required)throws IOException {
        if(!Files.isDirectory(output)||!Files.isDirectory(sources))fail("Missing compiler output or source root");
        try(var jar=new JarFile(artifact.toFile());var javaFiles=Files.walk(sources);var outputFiles=Files.walk(output)) {
            int sourceCount=0,classCount=0;
            for(var source:javaFiles.filter(Files::isRegularFile).filter(p->p.toString().endsWith(".java")).toList()) {
                String name=sources.relativize(source).toString().replace('\\','/');
                if(name.endsWith("package-info.java")||name.equals("module-info.java"))continue;
                String entry=name.substring(0,name.length()-5)+".class";
                if(jar.getJarEntry(entry)==null)fail("Missing compiled source: "+entry);
                sourceCount++;
            }
            if(sourceCount==0)fail("No Java sources checked");
            for(var file:outputFiles.filter(Files::isRegularFile).toList()) {
                String name=output.relativize(file).toString().replace('\\','/');
                var entry=jar.getJarEntry(name);
                if(entry==null)fail("Missing compiler output: "+name);
                try(var content=jar.getInputStream(entry)) {
                    if(!Arrays.equals(Files.readAllBytes(file),content.readAllBytes()))fail("Stale or corrupt entry: "+name);
                }
                if(name.endsWith(".class"))classCount++;
            }
            for(String name:required)if(jar.getJarEntry(name)==null)fail("Missing required entry: "+name);
            if(classCount==0)fail("No compiled classes checked");
            System.out.println("Verified "+artifact+": "+sourceCount+" source classes, "+classCount+" compiled classes and packaged resources.");
        }
    }
    private static void fail(String message)throws IOException {
        throw new IOException("Incomplete Maven artifact: "+message+". Installation aborted; rebuild from isolated Maven output.");
    }
}
