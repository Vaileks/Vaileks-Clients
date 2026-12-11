package vl.smoke;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.*;
import org.spongepowered.asm.mixin.MixinEnvironment;
import java.lang.reflect.*;
public final class NoNamesSmoke {
 static int ticks;
 static Class<?> cls(String n)throws Exception{return Class.forName("ru.bloodhelper.client."+n);}
 public static void start(){
  ClientLifecycleEvents.CLIENT_STARTED.register(mc->MixinEnvironment.getCurrentEnvironment().audit());
  ClientTickEvents.END_CLIENT_TICK.register(mc->{if(mc.getOverlay()!=null)return;try{
   if(++ticks==1){
    for(String name:new String[]{"modules.BetterNameVisibilityModule","modules.LunarNameTags","modules.LunarNameVisibility","modules.LunarNamePlacement"})try{cls(name);throw new AssertionError("Removed name implementation: "+name);}catch(ClassNotFoundException expected){}
    Object cfg=cls("BloodHelperClient").getMethod("config").invoke(null);Object settings=cfg.getClass().getField("betterNameVisibility").get(cfg);settings.getClass().getField("enabled").setBoolean(settings,true);
    if((boolean)cfg.getClass().getMethod("betterNameVisibilityEnabled").invoke(cfg))throw new AssertionError("Old config bypass");
    var type=cls("gui.BloodHelperScreen$Module");if(type.getEnumConstants().length!=65)throw new AssertionError("Registry length");
    for(Object value:type.getEnumConstants())if(((Enum<?>)value).name().contains("NAME_VISIBILITY"))throw new AssertionError("Name module visible");
    Object screen=cls("gui.BloodHelperScreen").getConstructor().newInstance();mc.setScreen((net.minecraft.client.gui.screen.Screen)screen);
    var rows=screen.getClass().getDeclaredMethod("rows",type);rows.setAccessible(true);
    for(Object module:type.getEnumConstants())rows.invoke(screen,module);
    System.out.println("NAMES_REMOVAL_SMOKE: PASS 65 module menus, old enabled config blocked, no enhanced name implementation; mixin audit passed");
   }
   if(ticks==30){System.out.println("NAMES_REMOVAL_SMOKE: PASS menu render and startup");mc.scheduleStop();}
  }catch(Throwable error){error.printStackTrace();System.exit(1);}});
 }
}
