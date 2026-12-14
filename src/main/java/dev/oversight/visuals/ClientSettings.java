package dev.oversight.visuals;

import net.minecraft.client.Minecraft;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.AtomicMoveNotSupportedException;
import java.util.Properties;

public final class ClientSettings {
    private static final Properties VALUES = new Properties();
    private static final Path FILE = Minecraft.getInstance().gameDirectory.toPath()
            .resolve("config").resolve("oversight_visuals.properties");
    private static final int[] PANEL_COLORS = {0x00141420,0x001B2030,0x0022182C,0x001B2928,0x002A2020};
    private static final int[] WATERMARK_COLORS = {0xFFB477FF,0xFF55D6FF,0xFFFF72B6,0xFF7CFF9B,0xFFFFC45C,0xFFFFFFFF};
    private static String language="en";
    private static int panelColor=0x00141420, watermarkColor=0xFFB477FF, panelAccent=0xFF9B5CFF, panelX=-1, panelY=-1, panelWidth=400, panelHeight=500;
    private static int panelAlpha=88, panelStyle=0, panelRadius=10;
    private static int animationSpeed=3, animationSmoothness=3, animationIntensity=3;
    private static float interfaceScale=1.0f;
    private static int trailStyle=0, pearlStyle=0, trailWidth=2, pearlWidth=2;
    private static int trailColor=0xFF9B5CFF, pearlColor=0xFF65E8FF;
    private static final int[] DOT_COLORS={0xFFE6B7FF,0xFF55D6FF,0xFFFF72B6,0xFF7CFF9B,0xFFFFC45C,0xFFFFFFFF,0xFFFF5555};
    private static int dotCrosshairRadius=1, dotCrosshairColor=0xFFE6B7FF;
    private static boolean dotCrosshairGradient=false, dotCrosshairRainbowPulse=false;
    private static boolean loaded;

    private ClientSettings() { }

    public static void load() {
        if(loaded)return;
        loaded=true;
        if(Files.exists(FILE))try(InputStream in=Files.newInputStream(FILE)) {
            VALUES.load(in);
            language=VALUES.getProperty("language","en");
            if(!language.equals("ru")&&!language.equals("en"))language="en";
            panelColor=parseColor(VALUES.getProperty("panelColor"),panelColor)&0x00FFFFFF;
            panelAccent=parseColor(VALUES.getProperty("panelAccent"),panelAccent);
            panelAlpha=clampAlpha(parseInt(VALUES.getProperty("panelAlpha"),88));
            panelStyle=clampPanelStyle(parseInt(VALUES.getProperty("panelStyle"),0));
            panelRadius=clampRadius(parseInt(VALUES.getProperty("panelRadius"),10));
            watermarkColor=parseColor(VALUES.getProperty("watermarkColor"),watermarkColor);
            panelX=parseInt(VALUES.getProperty("panelX"),-1);
            panelY=parseInt(VALUES.getProperty("panelY"),-1);
            panelWidth=clampPanelWidth(parseInt(VALUES.getProperty("panelWidth"),400));
            panelHeight=clampPanelHeight(parseInt(VALUES.getProperty("panelHeight"),500));
            animationSpeed=clampSetting(parseInt(VALUES.getProperty("animationSpeed"),3));
            animationSmoothness=clampSetting(parseInt(VALUES.getProperty("animationSmoothness"),3));
            animationIntensity=clampSetting(parseInt(VALUES.getProperty("animationIntensity"),3));
            interfaceScale=clampScale(parseFloat(VALUES.getProperty("interfaceScale"),1.0f));
            trailStyle=clampMode(parseInt(VALUES.getProperty("trailStyle"),0));
            pearlStyle=clampMode(parseInt(VALUES.getProperty("pearlStyle"),0));
            trailWidth=clampWidth(parseInt(VALUES.getProperty("trailWidth"),2));
            pearlWidth=clampWidth(parseInt(VALUES.getProperty("pearlWidth"),2));
            trailColor=parseColor(VALUES.getProperty("trailColor"),trailColor);
            pearlColor=parseColor(VALUES.getProperty("pearlColor"),pearlColor);
            dotCrosshairRadius=Math.max(0,Math.min(3,parseInt(VALUES.getProperty("dotCrosshairRadius"),1)));
            dotCrosshairColor=parseColor(VALUES.getProperty("dotCrosshairColor"),dotCrosshairColor);
            dotCrosshairGradient=Boolean.parseBoolean(VALUES.getProperty("dotCrosshairGradient","false"));
            dotCrosshairRainbowPulse=Boolean.parseBoolean(VALUES.getProperty("dotCrosshairRainbowPulse","false"));
        } catch(IOException exception) {
            System.err.println("[OVERSIGHT] Could not load settings: "+exception.getMessage());
        }
    }

    public static void save() {
        load();
        VALUES.setProperty("language",language);
        VALUES.setProperty("panelColor",Integer.toUnsignedString(panelColor));
        VALUES.setProperty("panelAccent",Integer.toUnsignedString(panelAccent));
        VALUES.setProperty("panelAlpha",Integer.toString(panelAlpha));
        VALUES.setProperty("panelStyle",Integer.toString(panelStyle));
        VALUES.setProperty("panelRadius",Integer.toString(panelRadius));
        VALUES.setProperty("watermarkColor",Integer.toUnsignedString(watermarkColor));
        VALUES.setProperty("panelX",Integer.toString(panelX));
        VALUES.setProperty("panelY",Integer.toString(panelY));
        VALUES.setProperty("panelWidth",Integer.toString(panelWidth));
        VALUES.setProperty("panelHeight",Integer.toString(panelHeight));
        VALUES.setProperty("animationSpeed",Integer.toString(animationSpeed));
        VALUES.setProperty("animationSmoothness",Integer.toString(animationSmoothness));
        VALUES.setProperty("animationIntensity",Integer.toString(animationIntensity));
        VALUES.setProperty("interfaceScale",Float.toString(interfaceScale));
        VALUES.setProperty("trailStyle",Integer.toString(trailStyle));
        VALUES.setProperty("pearlStyle",Integer.toString(pearlStyle));
        VALUES.setProperty("trailWidth",Integer.toString(trailWidth));
        VALUES.setProperty("pearlWidth",Integer.toString(pearlWidth));
        VALUES.setProperty("trailColor",Integer.toUnsignedString(trailColor));
        VALUES.setProperty("pearlColor",Integer.toUnsignedString(pearlColor));
        VALUES.setProperty("dotCrosshairRadius",Integer.toString(dotCrosshairRadius));
        VALUES.setProperty("dotCrosshairColor",Integer.toUnsignedString(dotCrosshairColor));
        VALUES.setProperty("dotCrosshairGradient",Boolean.toString(dotCrosshairGradient));
        VALUES.setProperty("dotCrosshairRainbowPulse",Boolean.toString(dotCrosshairRainbowPulse));
        Path temporary=FILE.resolveSibling(FILE.getFileName()+".tmp");
        try {
            Files.createDirectories(FILE.getParent());
            try(OutputStream out=Files.newOutputStream(temporary)){VALUES.store(out,"OVERSIGHT VISUALS settings");}
            try {
                Files.move(temporary,FILE,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
            } catch(AtomicMoveNotSupportedException ignored) {
                Files.move(temporary,FILE,StandardCopyOption.REPLACE_EXISTING);
            }
        } catch(IOException exception) {
            System.err.println("[OVERSIGHT] Could not save settings: "+exception.getMessage());
        } finally {
            try { Files.deleteIfExists(temporary); } catch(IOException ignored) { }
        }
    }

    public static String language(){load();return language;}
    public static boolean russian(){return language().equals("ru");}
    public static void toggleLanguage(){load();language=language.equals("en")?"ru":"en";save();}
    public static int panelColor(){load();int alpha=switch(panelStyle){case 1->255;case 2->Math.min(panelAlpha,58);case 3->Math.max(panelAlpha,78);case 5->Math.min(panelAlpha,38);default->panelAlpha;};return (alpha<<24)|(panelColor&0x00FFFFFF);}
    public static int panelAccent(){load();return panelAccent;}
    public static int panelAlpha(){load();return panelAlpha;}
    public static int panelStyle(){load();return panelStyle;}
    public static int panelRadius(){load();return panelRadius;}
    public static void cyclePanelAlpha(){panelAlpha=panelAlpha>=100?35:Math.min(100,panelAlpha+5);save();}
    public static void cyclePanelStyle(){panelStyle=(panelStyle+1)%6;save();}
    public static void cyclePanelRadius(){panelRadius=panelRadius>=18?0:panelRadius+3;save();}
    public static void cyclePanelAccent(){panelAccent=next(WATERMARK_COLORS,panelAccent);save();}
    public static int watermarkColor(){load();return watermarkColor;}
    public static void cyclePanelColor(){panelColor=next(PANEL_COLORS,panelColor)&0x00FFFFFF;save();}
    public static void cycleWatermarkColor(){watermarkColor=next(WATERMARK_COLORS,watermarkColor);save();}
    public static int panelX(){load();return panelX;}
    public static int panelY(){load();return panelY;}
    public static void setPanelPosition(int x,int y){panelX=x;panelY=y;save();}
    public static int panelWidth(){load();return panelWidth;}
    public static int panelHeight(){load();return panelHeight;}
    public static void setPanelSize(int w,int h){panelWidth=clampPanelWidth(w);panelHeight=clampPanelHeight(h);save();}
    public static int animationSpeed(){load();return animationSpeed;}
    public static int animationSmoothness(){load();return animationSmoothness;}
    public static int animationIntensity(){load();return animationIntensity;}
    public static float interfaceScale(){load();return interfaceScale;}
    public static void cycleInterfaceScale(){setInterfaceScale(interfaceScale>=1.25f?0.75f:interfaceScale+0.05f);}
    public static void decreaseInterfaceScale(){setInterfaceScale(interfaceScale-0.05f);}
    public static void increaseInterfaceScale(){setInterfaceScale(interfaceScale+0.05f);}
    public static void resetInterfaceScale(){setInterfaceScale(1.0f);}
    public static void setInterfaceScale(float value){interfaceScale=Math.round(clampScale(value)*100.0f)/100.0f;save();}
    public static void cycleAnimationSpeed(){animationSpeed=animationSpeed%5+1;save();}
    public static void cycleAnimationSmoothness(){animationSmoothness=animationSmoothness%5+1;save();}
    public static void cycleAnimationIntensity(){animationIntensity=animationIntensity%5+1;save();}
    public static int trailStyle(){load();return trailStyle;}
    public static int pearlStyle(){load();return pearlStyle;}
    public static int trailWidth(){load();return trailWidth;}
    public static int pearlWidth(){load();return pearlWidth;}
    public static int trailColor(){load();return trailColor;}
    public static int pearlColor(){load();return pearlColor;}
    public static void cycleTrailStyle(){trailStyle=(trailStyle+1)%4;save();}
    public static void cyclePearlStyle(){pearlStyle=(pearlStyle+1)%4;save();}
    public static void cycleTrailWidth(){trailWidth=trailWidth%4+1;save();}
    public static void cyclePearlWidth(){pearlWidth=pearlWidth%4+1;save();}
    public static void cycleTrailColor(){trailColor=next(WATERMARK_COLORS,trailColor);save();}
    public static void cyclePearlColor(){pearlColor=next(WATERMARK_COLORS,pearlColor);save();}
    public static int dotCrosshairRadius(){load();return dotCrosshairRadius;}
    public static int dotCrosshairColor(){load();return dotCrosshairColor;}
    public static boolean dotCrosshairGradient(){load();return dotCrosshairGradient;}
    public static boolean dotCrosshairRainbowPulse(){load();return dotCrosshairRainbowPulse;}
    public static void cycleDotCrosshairRadius(){dotCrosshairRadius=(dotCrosshairRadius+1)%4;save();}
    public static void cycleDotCrosshairColor(){dotCrosshairColor=next(DOT_COLORS,dotCrosshairColor);save();}
    public static void toggleDotCrosshairGradient(){dotCrosshairGradient=!dotCrosshairGradient;save();}
    public static void toggleDotCrosshairRainbowPulse(){dotCrosshairRainbowPulse=!dotCrosshairRainbowPulse;save();}
    private static int clampSetting(int value){return Math.max(1,Math.min(5,value));}
    private static int clampMode(int value){return Math.max(0,Math.min(3,value));}
    private static int clampPanelStyle(int value){return Math.max(0,Math.min(5,value));}
    private static int clampPanelWidth(int value){return Math.max(360,Math.min(900,value));}
    private static int clampPanelHeight(int value){return Math.max(420,Math.min(900,value));}
    private static int clampWidth(int value){return Math.max(1,Math.min(4,value));}
    private static int clampAlpha(int value){return Math.max(35,Math.min(100,value));}
    private static int clampRadius(int value){return Math.max(0,Math.min(18,value));}
    private static float clampScale(float value){return Math.max(0.50f,Math.min(1.25f,value));}
    private static float parseFloat(String value,float fallback){try{return value==null?fallback:Float.parseFloat(value);}catch(NumberFormatException ignored){return fallback;}}

    private static int next(int[] colors,int current) {
        for(int i=0;i<colors.length;i++)if(colors[i]==current)return colors[(i+1)%colors.length];
        return colors[0];
    }
    private static int parseColor(String value,int fallback) {
        try{return value==null?fallback:(int)Long.parseLong(value);}
        catch(NumberFormatException ignored){return fallback;}
    }
    private static int parseInt(String value,int fallback) {
        try{return value==null?fallback:Integer.parseInt(value);}
        catch(NumberFormatException ignored){return fallback;}
    }
}
