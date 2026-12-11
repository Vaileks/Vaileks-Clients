package pyz1k.smoke;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.*;
import org.spongepowered.asm.mixin.MixinEnvironment;
import pyz1k.Pyz1k;
import pyz1k.screen.menu.MenuScreen;
import com.google.gson.*;
import java.nio.file.*;
public final class NamesRemovalSmoke {
 static int ticks;
 public static void start(){
  ClientLifecycleEvents.CLIENT_STARTED.register(mc->MixinEnvironment.getCurrentEnvironment().audit());
  ClientTickEvents.END_CLIENT_TICK.register(mc->{if(mc.getOverlay()!=null)return;try{
   if(++ticks==1){
    var modules=Pyz1k.getInstance().getModuleManager().getModules();
    if(modules.size()!=33||modules.stream().anyMatch(m->m.getName().equals("BetterNameVisibility")))throw new AssertionError("name module registry");
    for(String name:new String[]{"pyz1k.extensions.FeatureModules$BetterNames","pyz1k.extensions.mixin.NamesMixin"}){
     try{Class.forName(name);throw new AssertionError("Removed name implementation: "+name);}catch(ClassNotFoundException expected){}
    }
    var manager=Pyz1k.getInstance().getConfigManager();manager.saveConfig("removed-names-regression");
    var pathMethod=manager.getClass().getDeclaredMethod("configPath",String.class);pathMethod.setAccessible(true);
    Path path=(Path)pathMethod.invoke(manager,"removed-names-regression");
    JsonObject json=JsonParser.parseString(Files.readString(path)).getAsJsonObject();
    JsonObject old=new JsonObject();old.addProperty("name","BetterNameVisibility");old.addProperty("enabled",true);old.addProperty("key",0);json.getAsJsonArray("modules").add(old);Files.writeString(path,json.toString());
    if(!manager.loadConfig("removed-names-regression"))throw new AssertionError("old name config rejected");
    if(modules.stream().anyMatch(m->m.getName().equals("BetterNameVisibility")))throw new AssertionError("old name config resurrected module");
    mc.setScreen(new MenuScreen(null));
    System.out.println("NAMES_REMOVAL_SMOKE: PASS 33 modules, removed implementation, legacy enabled config ignored, menu opened");
   }
   if(ticks==30){System.out.println("NAMES_REMOVAL_SMOKE: PASS menu render and startup");mc.scheduleStop();}
  }catch(Throwable error){error.printStackTrace();System.exit(1);}});
 }
}
