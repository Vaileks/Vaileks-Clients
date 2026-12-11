import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.nio.file.*;import java.net.*;import java.util.*;import java.util.zip.*;
public class VerifyNamesRemoved {
 public static void main(String[] args)throws Exception {
  String base="ru/bloodhelper/client/",enumName="ru.bloodhelper.client.gui.BloodHelperScreen$Module";
  for(String input:args){Path after=Path.of(input),before=Path.of("work/remove-names/before").resolve(after.getFileName());
   try(var oldLoader=new URLClassLoader(new URL[]{before.toUri().toURL()},null);var newLoader=new URLClassLoader(new URL[]{after.toUri().toURL()},null)){
    Class<?> oldType=Class.forName(enumName,true,oldLoader),newType=Class.forName(enumName,true,newLoader);
    List<String> expected=Arrays.stream(oldType.getEnumConstants()).map(v->((Enum<?>)v).name()).filter(n->!n.equals("BETTER_NAME_VISIBILITY")).toList();
    Object[] values=newType.getEnumConstants();if(values.length!=65)throw new AssertionError("registry length");
    var oldId=oldType.getDeclaredField("id");oldId.setAccessible(true);var newId=newType.getDeclaredField("id");newId.setAccessible(true);Map<String,Object> ids=new HashMap<>();for(Object v:oldType.getEnumConstants())ids.put(((Enum<?>)v).name(),oldId.get(v));
    for(int i=0;i<values.length;i++){Enum<?> v=(Enum<?>)values[i];if(!expected.get(i).equals(v.name())||v.ordinal()!=i||!newId.get(v).equals(ids.get(v.name())))throw new AssertionError("module identity: "+v);}
   }
   try(var z=new ZipFile(after.toFile());var old=new ZipFile(before.toFile())){
    for(var e:z.stream().toList())if(e.getName().endsWith(".class")){
     String name=e.getName().substring(0,e.getName().length()-6);if(RemoveNameVisibility.removed(name))throw new AssertionError("removed implementation "+name);
     ClassNode c=new ClassNode();new ClassReader(z.getInputStream(e).readAllBytes()).accept(c,0);
     for(MethodNode m:c.methods)for(var n:m.instructions)if(n instanceof MethodInsnNode call&&RemoveNameVisibility.removed(call.owner))throw new AssertionError("dangling call "+c.name+"."+m.name+" -> "+call.owner);
     if(name.equals(base+"config/ClientConfig")){
      var m=c.methods.stream().filter(v->v.name.equals("betterNameVisibilityEnabled")).findFirst().orElseThrow();
      if(m.instructions.getFirst().getOpcode()!=Opcodes.ICONST_0||m.instructions.getLast().getOpcode()!=Opcodes.IRETURN)throw new AssertionError("legacy config accessor can enable name changes");
     }
    }
    for(String name:List.of("vl/PrivacyGuard.class","visuals/MotionBlurRenderer.class","discord/DiscordPresence.class"))if(!Arrays.equals(old.getInputStream(old.getEntry(base+name)).readAllBytes(),z.getInputStream(z.getEntry(base+name)).readAllBytes()))throw new AssertionError("unrelated change "+name);
   }
   System.out.println("PASS "+after.getFileName()+": 65 retained identities/ordinals, no name implementation or dangling calls; old-config gate off; privacy, Discord and Motion Blur unchanged");
  }
 }
}
