package dev.oversight.visuals.gui;

import dev.pulsevisual.config.ConfigManager;
import dev.pulsevisual.gui.components.*;
import dev.pulsevisual.module.Module;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import java.util.List;

/** Inline settings editor for OVERSIGHT modules. */
final class PulseInlineSettings {
    private static final int PANEL = 0xFF171520;
    private static final int ROW = 0xFF242331;
    private static final int TEXT = 0xFFF2EEFA;
    private static final int MUTED = 0xFFAAA4B8;
    private static final int ACCENT = 0xFF9B5CFF;
    private static final int[] COLORS = {
        0xFF85EAF3,0xFFB285F3,0xFFFF72B6,0xFF7CFF9B,0xFFFFC45C,
        0xFFFFFFFF,0xFFFF5555,0xFF252535,0xFF4A90E2,0xFFFF8A45
    };

    private String moduleId;
    private int scroll;
    private NumberSetting dragging;
    private int currentWidth=244;

    boolean isOpen(String id) { return id.equals(moduleId); }
    void toggle(String id) {
        if (id.equals(moduleId)) close();
        else { moduleId=id; scroll=0; dragging=null; }
    }
    void close() { moduleId=null; dragging=null; }
    boolean isOpen() { return moduleId!=null; }

    private Module module() {
        if(moduleId==null)return null;
        String category=switch(moduleId) {
            case "pulse_general" -> "General";
            case "pulse_view_model" -> "View Model";
            case "pulse_swing" -> "Swing";
            case "pulse_player" -> "Player";
            case "pulse_trails" -> "Trails";
            case "pulse_hud" -> "HUD";
            case "pulse_theme" -> "Theme";
            case "pulse_fire" -> "Fire";
            case "pulse_pearl" -> "Pearl Tracer";
            default -> "";
        };
        return dev.pulsevisual.module.ModuleManager.in(category).stream().findFirst().orElse(null);
    }
    private List<Setting<?>> settings() {
        Module m=module();
        return m==null?List.of():m.visibleSettings();
    }
    private int desiredHeight() { return Math.min(244, settings().size()*27+12); }
    private int panelWidth(int x,int maxRight) { return Math.max(120,Math.min(244,maxRight-x)); }
    private int panelY(int y,int minTop,int maxBottom) {
        int h=Math.min(desiredHeight(),Math.max(1,maxBottom-minTop));
        int py=y;
        if(py+h>maxBottom)py=y-h-31;
        return Math.max(minTop,Math.min(py,maxBottom-h));
    }
    int panelTop(int y,int minTop,int maxBottom) { return panelY(y,minTop,maxBottom); }
    int panelBottom(int y,int minTop,int maxBottom) { return panelY(y,minTop,maxBottom)+Math.min(desiredHeight(),Math.max(1,maxBottom-minTop)); }
    int panelHeight(int minTop,int maxBottom) { return Math.min(desiredHeight(),Math.max(1,maxBottom-minTop)); }

    void render(GuiGraphics g, Font font, int x, int y, int minTop, int maxBottom, int maxRight, int mouseX, int mouseY) {
        Module m=module();
        if(m==null)return;
        int w=panelWidth(x,maxRight), rowH=27;
        currentWidth=w;
        int h=panelHeight(minTop,maxBottom);
        int py=panelY(y,minTop,maxBottom);
        g.fill(x,py,x+w,py+h,PANEL);
        g.fill(x,py,x+w,py+2,ACCENT);
        g.drawString(font,sectionTitle(moduleId),x+8,py+8,TEXT,false);
        g.drawString(font,"ESC",x+w-28,py+8,MUTED,false);
        int visible=Math.max(1,(h-34)/rowH);
        int maxScroll=Math.max(0,settings().size()-visible);
        scroll=Math.max(0,Math.min(scroll,maxScroll));
        g.enableScissor(x+4,py+24,x+w-4,py+h-5);
        for(int i=scroll;i<Math.min(settings().size(),scroll+visible);i++) {
            Setting<?> s=settings().get(i);
            int ry=py+27+(i-scroll)*rowH;
            g.fill(x+5,ry,x+w-5,ry+23,ROW);
            String name=ru(s.name());
            if(name.length()>24)name=name.substring(0,23)+"…";
            g.drawString(font,name,x+10,ry+4,TEXT,false);
            if(s instanceof BooleanSetting b) {
                String v=b.get()?"ВКЛ":"ВЫКЛ";
                g.drawString(font,v,x+w-42,ry+4,b.get()?ACCENT:MUTED,false);
            } else if(s instanceof ModeSetting mode) {
                String v=ruOption(mode.get())+" ↻";
                if(font.width(v)>105)v="Выбрать ▾";
                g.drawString(font,v,x+w-112,ry+4,ACCENT,false);
            } else if(s instanceof NumberSetting n) {
                int sx=x+10, sw=w-76, sy=ry+18;
                g.fill(sx,sy,sx+sw,sy+3,0xFF514B5E);
                g.fill(sx,sy,sx+Math.max(1,Math.round(sw*n.fraction())),sy+3,ACCENT);
                String v=n.integer?Integer.toString(Math.round(n.get())):String.format(java.util.Locale.ROOT,"%.2f",n.get());
                g.drawString(font,v,x+w-55,ry+4,TEXT,false);
            } else if(s instanceof ColorSetting c) {
                g.fill(x+w-39,ry+4,x+w-14,ry+18,c.get());
                g.drawString(font,"▾",x+w-52,ry+4,ACCENT,false);
            } else if(s instanceof ActionSetting) {
                g.drawString(font,"ВЫПОЛНИТЬ",x+w-82,ry+4,ACCENT,false);
            }
        }
        g.disableScissor();
        if(maxScroll>0) {
            int track=h-31, thumb=Math.max(15,track*visible/settings().size());
            int ty=py+26+(track-thumb)*scroll/maxScroll;
            g.fill(x+w-3,py+26,x+w-2,py+26+track,0x665D566A);
            g.fill(x+w-3,ty,x+w-2,ty+thumb,ACCENT);
        }
        // All controls stay inside the compact settings card; no floating dropdowns.
    }

    boolean click(double mx,double my,int x,int y,int minTop,int maxBottom,int maxRight) {
        if(moduleId==null)return false;
        int w=panelWidth(x,maxRight),h=panelHeight(minTop,maxBottom),py=panelY(y,minTop,maxBottom);
        currentWidth=w;
        int visible=Math.max(1,(h-34)/27);
        if(mx<x||mx>x+w||my<py+24||my>py+h)return false;
        if(my<py+27)return true;
        int rowOffset=(int)(my-(py+27));
        if(rowOffset%27>=23)return true;
        int index=scroll+rowOffset/27;
        if(index<0||index>=settings().size())return true;
        Setting<?> s=settings().get(index);
        int ry=py+27+(index-scroll)*27;
        if(s instanceof BooleanSetting b)b.toggle();
        else if(s instanceof ModeSetting mode) {
            int current=java.util.Arrays.asList(mode.options).indexOf(mode.get());
            mode.set(mode.options[(current+1+mode.options.length)%mode.options.length]);
            ConfigManager.save();
        }
        else if(s instanceof ColorSetting color) {
            int current=-1;
            for(int i=0;i<COLORS.length;i++)if(COLORS[i]==color.get()){current=i;break;}
            color.set(COLORS[(current+1+COLORS.length)%COLORS.length]);
            ConfigManager.save();
        }
        else if(s instanceof ActionSetting action)action.run();
        else if(s instanceof NumberSetting n) {
            int sx=x+10,sw=w-76;
            float step=n.integer?1:(n.max-n.min>5?0.1f:0.01f);
            if(mx<sx) n.set(n.get()-step);
            else if(mx>sx+sw)n.set(n.get()+step);
            else {dragging=n;numberAt(mx,x);}
        }
        return true;
    }
    private void numberAt(double mx,int x) {
        if(dragging==null)return;
        int sx=x+10,sw=currentWidth-76;
        float f=(float)Math.max(0,Math.min(1,(mx-sx)/sw));
        float value=dragging.min+f*(dragging.max-dragging.min);
        dragging.preview(dragging.integer?(float)Math.round(value):value);
    }
    boolean drag(double mx,int x) { if(dragging==null)return false;numberAt(mx,x);return true; }
    boolean release() { if(dragging==null)return false;dragging=null;ConfigManager.save();return true; }
    boolean scroll(double amount,int minTop,int maxBottom) {
        if(!isOpen()||settings().size()<1)return false;
        int visible=Math.max(1,(panelHeight(minTop,maxBottom)-34)/27);
        int max=Math.max(0,settings().size()-visible);
        scroll=Math.max(0,Math.min(max,scroll-(int)Math.signum(amount)*2));
        return true;
    }

    private String sectionTitle(String id) {
        return switch(id) {
            case "pulse_general" -> "Основные эффекты";
            case "pulse_view_model" -> "Положение рук";
            case "pulse_swing" -> "Анимация взмаха";
            case "pulse_player" -> "Эффекты игрока";
            case "pulse_trails" -> "Следы";
            case "pulse_hud" -> "Интерфейс";
            case "pulse_theme" -> "Оформление";
            case "pulse_fire" -> "Огонь от первого лица";
            case "pulse_pearl" -> "След жемчуга Края";
            default -> "Настройки";
        };
    }

    private String ruOption(String value) {
        return switch(value) {
            case "Smooth" -> "Плавно";
            case "Linear" -> "Линейно";
            case "Vanilla" -> "Стандартно";
            case "Pulse" -> "Пульсация";
            case "Rainbow" -> "Радуга";
            case "Gradient" -> "Градиент";
            case "Static" -> "Статично";
            case "Classic" -> "Классический";
            case "Modern" -> "Современный";
            case "Circle" -> "Круг";
            case "Square" -> "Квадрат";
            case "Line" -> "Линия";
            case "Off" -> "Выкл.";
            case "On" -> "Вкл.";
            default -> value;
        };
    }
    private String ru(String s) {
        return switch(s) {
            case "Enable View Model" -> "Включить View Model";
            case "Edit hand" -> "Выбор руки";
            case "Preset" -> "Пресет";
            case "Position X" -> "Положение X";
            case "Position Y" -> "Положение Y";
            case "Position Z" -> "Положение Z";
            case "Rotation X" -> "Вращение X";
            case "Rotation Y" -> "Вращение Y";
            case "Rotation Z" -> "Вращение Z";
            case "Scale" -> "Масштаб";
            case "Mirror Settings" -> "Зеркально скопировать";
            case "Reset View Model" -> "Сбросить View Model";
            case "Animation" -> "Анимация";
            case "Swing Speed" -> "Скорость взмаха";
            case "Swing Duration" -> "Длительность";
            case "Swing Strength" -> "Сила взмаха";
            case "Easing" -> "Сглаживание";
            case "Smoothness" -> "Плавность";
            case "Enable Trails" -> "Включить следы";
            case "Mode" -> "Режим";
            case "Trail Color" -> "Цвет следа";
            case "Secondary Color" -> "Дополнительный цвет";
            case "Width" -> "Ширина";
            case "Length (seconds)" -> "Длина (сек.)";
            case "Fade Speed" -> "Скорость затухания";
            case "Alpha" -> "Прозрачность";
            case "Glow Strength" -> "Сила свечения";
            case "Rainbow Speed" -> "Скорость радуги";
            case "Gradient" -> "Градиент";
            case "Height" -> "Высота";
            case "Enable China Hat" -> "Включить China Hat";
            case "Color" -> "Цвет";
            case "Size" -> "Размер";
            case "Rotation Speed" -> "Скорость вращения";
            case "Style" -> "Стиль";
            case "Rainbow Mode" -> "Радужный режим";
            case "Gradient Mode" -> "Режим градиента";
            case "Customize vanilla crosshair" -> "Настроить стандартный прицел";
            case "Crosshair Size" -> "Размер прицела";
            case "Crosshair Opacity" -> "Прозрачность прицела";
            case "Animated HUD" -> "Анимированный HUD";
            case "Menu Scale" -> "Масштаб меню";
            case "Panel Style" -> "Стиль панели";
            case "Font" -> "Шрифт";
            case "Menu Animations" -> "Анимации меню";
            case "Text Shadow" -> "Тень текста";
            case "Primary Color" -> "Основной цвет";
            case "Accent Color" -> "Акцентный цвет";
            case "Background Color" -> "Цвет фона";
            case "Text Color" -> "Цвет текста";
            case "Enabled Modules" -> "Включённые модули";
            case "Slider & Toggle" -> "Ползунки и переключатели";
            case "Opacity" -> "Непрозрачность";
            case "Blur Intensity" -> "Сила размытия";
            case "Corner Radius" -> "Скругление углов";
            case "Fire Height (%)" -> "Высота огня (%)";
            case "Normal hit particles" -> "Обычные частицы удара";
            case "Critical hit particles" -> "Критические частицы";
            case "Hit flash" -> "Вспышка при ударе";
            case "Item & weapon aura" -> "Аура предмета и оружия";
            case "Particle count" -> "Количество частиц";
            case "Intensity" -> "Интенсивность";
            case "Hit particles" -> "Частицы удара";
            case "Hit shape" -> "Форма эффекта";
            case "Enable" -> "Включить";
            case "Enabled" -> "Включено";
            case "Disabled" -> "Отключено";
            case "Position" -> "Положение";
            case "Rotation" -> "Вращение";
            case "Horizontal" -> "По горизонтали";
            case "Vertical" -> "По вертикали";
            case "Left hand" -> "Левая рука";
            case "Right hand" -> "Правая рука";
            case "Main hand" -> "Основная рука";
            case "Off hand" -> "Вторая рука";
            case "Show" -> "Показывать";
            case "Hide" -> "Скрыть";
            case "Particles" -> "Частицы";
            case "Flash" -> "Вспышка";
            case "Aura" -> "Аура";
            case "Speed" -> "Скорость";
            case "Duration" -> "Длительность";
            case "Strength" -> "Сила";
            case "Distance" -> "Дистанция";
            case "Offset X" -> "Смещение X";
            case "Offset Y" -> "Смещение Y";
            case "Offset Z" -> "Смещение Z";
            case "Red" -> "Красный";
            case "Green" -> "Зелёный";
            case "Blue" -> "Синий";
            case "White" -> "Белый";
            case "Black" -> "Чёрный";
            case "Default" -> "По умолчанию";
            case "Classic" -> "Классический";
            case "Modern" -> "Современный";
            case "Circle" -> "Круг";
            case "Square" -> "Квадрат";
            case "Line" -> "Линия";
            case "None" -> "Нет";
            default -> s;
        };
    }
}
