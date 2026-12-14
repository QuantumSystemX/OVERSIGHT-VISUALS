package dev.oversight.visuals.gui;

import dev.oversight.visuals.ClientSettings;
import dev.oversight.visuals.module.Category;
import dev.oversight.visuals.module.Module;
import dev.oversight.visuals.module.ModuleManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.List;
import java.util.Locale;
import org.lwjgl.glfw.GLFW;

public final class ModuleMenuScreen extends Screen {
    private int W=400,H=500;
    private static final int SIDE=124,ACCENT=0xFF9B5CFF,TEXT=0xFFF2EEFA,MUTED=0xFFAAA4B8;
    private final ModuleManager manager;
    private Category category=Category.VISUALS;
    private boolean settings,dragging,resizing,dotSettingsOpen;
    private final PulseInlineSettings pulseSettings=new PulseInlineSettings();
    private int pulseAnchorY;
    private int scrollOffset;
    private int left,top;
    private double offsetX,offsetY;
    private EditBox search;
    private final long openedAt=System.currentTimeMillis();

    public ModuleMenuScreen(ModuleManager manager){super(Component.literal("OVERSIGHT VISUALS"));this.manager=manager;}
    private String tr(String ru,String en){return ClientSettings.russian()?ru:en;}

    @Override protected void init(){
        float scale=ClientSettings.interfaceScale();
        W=ClientSettings.panelWidth();H=ClientSettings.panelHeight();
        left=ClientSettings.panelX()<0?(width-Math.round(W*scale))/2:ClientSettings.panelX();
        top=ClientSettings.panelY()<0?(height-Math.round(H*scale))/2:ClientSettings.panelY();
        clamp();
        search=new EditBox(font,left+Math.round(139*ClientSettings.interfaceScale()),top+Math.round(51*ClientSettings.interfaceScale()),Math.max(40,Math.round((W-151)*ClientSettings.interfaceScale())),Math.max(12,Math.round(19*ClientSettings.interfaceScale())),Component.literal("Search"));
        search.setHint(Component.literal(tr("Поиск...","Search...")));
        search.setMaxLength(48);
        addRenderableWidget(search);
    }

    private void clamp(){float s=ClientSettings.interfaceScale();W=Math.max(360,Math.min(W,Math.max(360,(int)Math.floor(width/s))));H=Math.max(420,Math.min(H,Math.max(420,(int)Math.floor(height/s))));left=Math.max(0,Math.min(left,Math.max(0,width-Math.round(W*s))));top=Math.max(0,Math.min(top,Math.max(0,height-Math.round(H*s))));}
    private int layoutY(int base){double factor=Math.min(1.0,Math.max(0.82,(H-50)/450.0));return top+(int)Math.round((base-top)*factor);}
    private double toUiX(double x){return left+(x-left)/ClientSettings.interfaceScale();}
    private double toUiY(double y){return top+(y-top)/ClientSettings.interfaceScale();}
    private int screenX(int x){return Math.round(left+(x-left)*ClientSettings.interfaceScale());}
    private int screenY(int y){return Math.round(top+(y-top)*ClientSettings.interfaceScale());}
    private List<Module> visibleModules(){
        String q=search==null?"":search.getValue().trim().toLowerCase(Locale.ROOT);
        return manager.getByCategory(category).stream().filter(m->q.isEmpty()
                ||m.getName().toLowerCase(Locale.ROOT).contains(q)
                ||m.getDescription().toLowerCase(Locale.ROOT).contains(q)
                ||moduleName(m).toLowerCase(Locale.ROOT).contains(q)
                ||moduleDescription(m).toLowerCase(Locale.ROOT).contains(q)
                ||m.getId().contains(q)).toList();
    }

    @Override public void render(GuiGraphics g,int mx,int my,float delta){
        double raw=(System.currentTimeMillis()-openedAt)/220.0;
        float t=(float)Math.min(1.0,Math.max(0.0,raw));
        float openProgress=t*t*(3.0f-2.0f*t);
        float animatedScale=0.965f+0.035f*openProgress;
        float uiScale=ClientSettings.interfaceScale();
        int uiMouseX=(int)Math.round(toUiX(mx)),uiMouseY=(int)Math.round(toUiY(my));
        g.pose().pushMatrix();
        g.pose().translate((float)(left*(1.0-uiScale)),(float)(top*(1.0-uiScale)));
        g.pose().scale(uiScale,uiScale);
        g.pose().translate(W*0.5f,H*0.5f);
        g.pose().scale(animatedScale,animatedScale);
        g.pose().translate(-W*0.5f,-H*0.5f);
        g.enableScissor(left,top,left+W,top+Math.max(1,(int)(H*openProgress)));
        int right=left+W,bottom=top+H;
        drawRoundedPanel(g,left,top,W,H,ClientSettings.panelColor(),ClientSettings.panelRadius());
        int sidebarAlpha=(ClientSettings.panelColor()>>>24)&255;
        g.fill(left+1,top+ClientSettings.panelRadius(),left+SIDE,bottom-ClientSettings.panelRadius(),(Math.max(0,sidebarAlpha-8)<<24)|0x001B1B2A);
        if(ClientSettings.panelStyle()==3){
            g.fill(left-2,top+ClientSettings.panelRadius(),left+1,bottom-ClientSettings.panelRadius(),0x889B5CFF);
            g.fill(right-1,top+ClientSettings.panelRadius(),right+2,bottom-ClientSettings.panelRadius(),0x889B5CFF);
            g.fill(left+ClientSettings.panelRadius(),top-2,right-ClientSettings.panelRadius(),top+1,0xAA9B5CFF);
            g.fill(left+ClientSettings.panelRadius(),bottom-1,right-ClientSettings.panelRadius(),bottom+2,0xAA9B5CFF);
        }
        if(ClientSettings.panelStyle()==4){
            int innerLeft=left+ClientSettings.panelRadius(),innerRight=right-ClientSettings.panelRadius();
            int segment=Math.max(1,(innerRight-innerLeft)/24);
            for(int i=0;i<24;i++){
                int sx=innerLeft+i*segment;
                int mix=(int)(155+(100.0*i/23.0));
                int color=(mix<<24)|((155-(i*70/23))<<16)|((92+(i*100/23))<<8)|255;
                g.fill(sx,top+3,Math.min(innerRight,sx+segment+1),top+6,color);
            }
        } else if(ClientSettings.panelStyle()!=2){
            g.fill(left+ClientSettings.panelRadius(),top,right-ClientSettings.panelRadius(),top+3,ClientSettings.panelAccent());
        }
        if(ClientSettings.panelStyle()==5){
            int outline=0xCC9B5CFF;
            g.fill(left,top+ClientSettings.panelRadius(),left+1,bottom-ClientSettings.panelRadius(),outline);
            g.fill(right-1,top+ClientSettings.panelRadius(),right,bottom-ClientSettings.panelRadius(),outline);
            g.fill(left+ClientSettings.panelRadius(),top,right-ClientSettings.panelRadius(),top+1,outline);
            g.fill(left+ClientSettings.panelRadius(),bottom-1,right-ClientSettings.panelRadius(),bottom,outline);
        }
        g.fill(left,top+42,right,top+43,0x553F3A50);
        g.drawString(font,"OVERSIGHT",left+14,top+12,TEXT,false);
        g.drawString(font,tr("КЛИЕНТСКИЙ МОДУЛЬ","VISUALS / CLIENT"),left+14,top+26,MUTED,false);
        g.drawString(font,tr("ПЕРЕТАСКИВАЙ ЗДЕСЬ","DRAG HERE"),left+264,top+17,MUTED,false);

        int cy=top+55;
        for(Category c:Category.values()){
            boolean active=!settings&&c==category,hover=uiMouseX>=left+7&&uiMouseX<=left+SIDE-7&&uiMouseY>=cy&&uiMouseY<=cy+22;
            if(active||hover)g.fill(left+7,cy,left+SIDE-7,cy+22,active?0xFF352447:0xFF292535);
            if(active)g.fill(left+7,cy,left+10,cy+22,ClientSettings.panelAccent());
            g.drawString(font,categoryName(c),left+17,cy+7,active?TEXT:MUTED,false);cy+=25;
        }
        int sy=cy+5;boolean sh=uiMouseX>=left+7&&uiMouseX<=left+SIDE-7&&uiMouseY>=sy&&uiMouseY<=sy+23;
        if(settings||sh)g.fill(left+7,sy,left+SIDE-7,sy+23,settings?0xFF352447:0xFF292535);
        if(settings)g.fill(left+7,sy,left+10,sy+23,ClientSettings.panelAccent());
        g.drawString(font,tr("Настройки","Settings"),left+17,sy+7,settings?TEXT:MUTED,false);

        int x=left+139;
        if(settings)renderSettings(g,x);
        else{
            g.drawString(font,categoryName(category),x,top+18,TEXT,false);
            g.drawString(font,tr("МОДУЛИ","MODULES"),x,top+34,MUTED,false);
            List<Module> list=visibleModules();
            int rows=visibleRows();
            scrollOffset=Math.max(0,Math.min(scrollOffset,Math.max(0,list.size()-rows)));
            int listTop=top+90;
            g.enableScissor(left+132,listTop-5,right-10,bottom-26);
            for(int i=scrollOffset;i<Math.min(list.size(),scrollOffset+rows);i++){
                Module m=list.get(i);
                int y=listTop+(i-scrollOffset)*31;
                g.fill(x-6,y-4,right-18,y+25,0xFF242331);
                g.drawString(font,moduleName(m),x,y+1,TEXT,false);
                if(m.getId().startsWith("pulse_"))g.drawString(font,tr("НАСТРОЙКИ","SETTINGS"),right-70,y+1,ACCENT,false);
                else g.drawString(font,m.isEnabled()?tr("ВКЛ","ON"):tr("ВЫКЛ","OFF"),right-49,y+1,m.isEnabled()?ACCENT:MUTED,false);
                g.drawString(font,fitDescription(moduleDescription(m),Math.max(0,right-22-x)),x,y+13,MUTED,false);
                if(m.getId().equals("dot_crosshair"))g.drawString(font,dotSettingsOpen?"▼":"▾",right-34,y+5,ACCENT,false);
                if(m.getId().startsWith("pulse_"))g.drawString(font,pulseSettings.isOpen(m.getId())?"▼":"▾",right-34,y+5,ACCENT,false);
            }
            g.disableScissor();
            if(dotSettingsOpen && category==Category.VISUALS)renderDotCrosshairSettings(g,x);
            if(pulseSettings.isOpen())pulseSettings.render(g,font,x,pulseAnchorY+28,top+50,bottom-26,uiMouseX,uiMouseY);
            if(list.isEmpty())g.drawString(font,tr("Модули не найдены","No modules found"),x,top+85,MUTED,false);
            else if(list.size()>rows){
                int trackTop=listTop-2,trackBottom=bottom-30,trackHeight=trackBottom-trackTop;
                int thumbHeight=Math.max(18,trackHeight*rows/list.size());
                int maxScroll=list.size()-rows;
                int thumbTop=trackTop+(trackHeight-thumbHeight)*scrollOffset/maxScroll;
                g.fill(right-8,trackTop,right-5,trackBottom,0x665D566A);
                g.fill(right-8,thumbTop,right-5,thumbTop+thumbHeight,ACCENT);
            }
        }
        search.visible=!settings;
        search.setX(left+Math.round(139*uiScale));
        search.setY(top+Math.round(51*uiScale));
        search.setWidth(Math.max(40,Math.round((W-151)*uiScale)));
        g.drawString(font,"RIGHT SHIFT · "+tr("ЗАКРЫТЬ","CLOSE"),left+13,bottom-17,MUTED,false);
        g.drawString(font,"v0.7.7v5",right-60,bottom-17,MUTED,false);
        int grip=ClientSettings.panelAccent();
        for(int i=0;i<3;i++)g.fill(right-5-i*4,bottom-3,right-3-i*4,bottom-5,grip);
        g.disableScissor();
        g.pose().popMatrix();
        if(search.visible)search.render(g,mx,my,delta);
    }

    private String fitDescription(String value,int maxWidth){
        if(maxWidth<=0)return "";
        if(font.width(value)<=maxWidth)return value;
        String suffix="…";
        int end=value.length();
        while(end>0&&font.width(value.substring(0,end)+suffix)>maxWidth)end--;
        return end==0?"":value.substring(0,end).stripTrailing()+suffix;
    }

    private void drawRoundedPanel(GuiGraphics g,int x,int y,int w,int h,int color,int radius){
        int r=Math.max(0,Math.min(radius,Math.min(w,h)/2));
        if(r==0){g.fill(x,y,x+w,y+h,color);return;}
        g.fill(x+r,y,x+w-r,y+h,color);
        g.fill(x,y+r,x+w,y+h-r,color);
        for(int row=0;row<r;row++){
            int dy=r-row;
            int inset=r-(int)Math.floor(Math.sqrt((double)r*r-(double)dy*dy));
            g.fill(x+inset,y+row,x+w-inset,y+row+1,color);
            g.fill(x+inset,y+h-row-1,x+w-inset,y+h-row,color);
        }
    }

    private void renderSettings(GuiGraphics g,int x){
        g.drawString(font,tr("НАСТРОЙКИ","SETTINGS"),x,layoutY(top+18),TEXT,false);
        setting(g,x,layoutY(top+61),tr("Язык: ","Language: ")+ClientSettings.language().toUpperCase(Locale.ROOT));
        setting(g,x,layoutY(top+88),tr("Цвет панели","Panel color"));
        setting(g,x,layoutY(top+110),tr("Прозрачность: ","Opacity: ")+ClientSettings.panelAlpha()+"%");
        setting(g,x,layoutY(top+132),tr("Стиль: ","Style: ")+panelStyleName(ClientSettings.panelStyle()));
        setting(g,x,layoutY(top+154),tr("Скругление: ","Corner radius: ")+ClientSettings.panelRadius());
        setting(g,x,layoutY(top+176),tr("Акцентный цвет","Accent color"));
        g.fill(x+font.width(tr("Акцентный цвет","Accent color"))+7,layoutY(top+177),x+font.width(tr("Акцентный цвет","Accent color"))+27,layoutY(top+190),ClientSettings.panelAccent());
        setting(g,x,layoutY(top+202),tr("Цвет ватермарка","Watermark color"));
        setting(g,x,layoutY(top+221),tr("Следующий цвет ватермарка","Next watermark color"));
        g.fill(x,layoutY(top+244),x+24,layoutY(top+260),ClientSettings.watermarkColor());
        setting(g,x,layoutY(top+260),tr("Скорость анимаций: ","Animation speed: ")+ClientSettings.animationSpeed()+"/5");
        setting(g,x,layoutY(top+279),tr("Плавность: ","Smoothness: ")+ClientSettings.animationSmoothness()+"/5");
        setting(g,x,layoutY(top+298),tr("Интенсивность: ","Intensity: ")+ClientSettings.animationIntensity()+"/5");
        setting(g,x,layoutY(top+326),tr("Стиль следа: ","Trail style: ")+styleName(ClientSettings.trailStyle()));
        setting(g,x,layoutY(top+345),tr("Ширина следа: ","Trail width: ")+ClientSettings.trailWidth());
        setting(g,x,layoutY(top+364),tr("Цвет следа","Trail color"));
        setting(g,x,layoutY(top+383),tr("Стиль жемчуга: ","Pearl style: ")+styleName(ClientSettings.pearlStyle()));
        setting(g,x,layoutY(top+402),tr("Ширина жемчуга: ","Pearl width: ")+ClientSettings.pearlWidth());
        setting(g,x,layoutY(top+421),tr("Цвет жемчуга","Pearl color"));
        g.drawString(font,tr("Размер интерфейса: ","Interface scale: ")+Math.round(ClientSettings.interfaceScale()*100)+"%",x,layoutY(top+451),TEXT,false);
        scaleButton(g,x+4,layoutY(top+468),"−");
        scaleButton(g,x+48,layoutY(top+468),"+");
        scaleButton(g,x+92,layoutY(top+468),"100%");
    }
    private void renderDotCrosshairSettings(GuiGraphics g,int x) {
        int y=top+119;
        int w=rightEdge()-x-8;
        g.fill(x-5,y,x+w,y+104,0xFF171520);
        g.fill(x-5,y,x+w,y+2,ACCENT);
        g.drawString(font,tr("НАСТРОЙКИ ТОЧКИ","DOT SETTINGS"),x,y+8,TEXT,false);
        setting(g,x,y+25,tr("Скругление: ","Roundness: ")+dotRadiusName(ClientSettings.dotCrosshairRadius()));
        setting(g,x,y+44,tr("Цвет: ","Color: ")+dotColorName(ClientSettings.dotCrosshairColor()));
        g.fill(x+font.width(tr("Цвет: ","Color: "))+font.width(dotColorName(ClientSettings.dotCrosshairColor()))+8,y+46,
                x+font.width(tr("Цвет: ","Color: "))+font.width(dotColorName(ClientSettings.dotCrosshairColor()))+23,y+58,
                ClientSettings.dotCrosshairColor());
        setting(g,x,y+63,tr("Градиент: ","Gradient: ")+(ClientSettings.dotCrosshairGradient()?tr("ВКЛ","ON"):tr("ВЫКЛ","OFF")));
        setting(g,x,y+82,tr("Радужная пульсация: ","Rainbow pulse: ")+(ClientSettings.dotCrosshairRainbowPulse()?tr("ВКЛ","ON"):tr("ВЫКЛ","OFF")));
    }
    private int rightEdge(){return left+W;}
    private String dotRadiusName(int value){return switch(value){case 1->tr("Мягкое","Soft");case 2->tr("Круглое","Rounded");case 3->tr("Круг","Circle");default->tr("Квадрат","Square");};}
    private String dotColorName(int color){
        if(color==0xFFE6B7FF)return tr("Фиолетовый","Violet");
        if(color==0xFF55D6FF)return tr("Голубой","Cyan");
        if(color==0xFFFF72B6)return tr("Розовый","Pink");
        if(color==0xFF7CFF9B)return tr("Зелёный","Green");
        if(color==0xFFFFC45C)return tr("Оранжевый","Orange");
        if(color==0xFFFFFFFF)return tr("Белый","White");
        if(color==0xFFFF5555)return tr("Красный","Red");
        return tr("Цвет","Color");
    }

    private String panelStyleName(int style){return switch(style){case 1->tr("Сплошной","Solid");case 2->tr("Минимализм","Minimal");case 3->tr("Неон","Neon");case 4->tr("Градиент","Gradient");case 5->tr("Контур","Outline");default->tr("Стекло","Glass");};}
    private String styleName(int style){return switch(style){case 1->tr("Радуга","Rainbow");case 2->tr("Пульсация","Pulse");case 3->tr("Затухание","Fade");default->tr("Линия","Line");};}
    private void setting(GuiGraphics g,int x,int y,String label){g.fill(x-5,y-4,left+W-13,y+17,0xFF242331);g.drawString(font,label,x,y+2,TEXT,false);}
    private void scaleButton(GuiGraphics g,int x,int y,String label){
        int w=label.equals("100%")?48:38;
        g.fill(x,y,x+w,y+19,0xFF352447);
        int textWidth=font.width(label);
        g.drawString(font,label,x+(w-textWidth)/2,y+6,TEXT,false);
    }

    private String categoryName(Category c){
        if(!ClientSettings.russian())return c.getDisplayName();
        return switch(c){case VISUALS->"Визуализация";case HUD->"Интерфейс";case ANIMATIONS->"Анимации";case RENDER->"Рендер";case UTILITY->"Утилиты";case COSMETIC->"Косметика";case SERVER->"Сервер";};
    }
    private String moduleName(Module m){
        String integratedName=switch(m.getId()){
            case "pulse_general"->tr("Основные эффекты","General Effects");
            case "pulse_view_model"->tr("Положение рук","Hand Position");
            case "pulse_swing"->tr("Анимация взмаха","Swing Animation");
            case "pulse_player"->tr("Эффекты игрока","Player Effects");
            case "pulse_trails"->tr("Следы","Trails");
            case "pulse_hud"->"HUD";
            case "pulse_theme"->tr("Оформление","Appearance");
            case "pulse_fire"->tr("Огонь от первого лица","First-Person Fire");
            case "pulse_pearl"->tr("След жемчуга Края","Ender Pearl Trail");
            default->null;
        };
        if(integratedName!=null)return integratedName;
        if(!ClientSettings.russian())return m.getName();
        return switch(m.getId()){
            case "watermark"->"Название клиента";
            case "dot_crosshair"->"Точечный прицел";
            case "hit_color"->"Подсветка при ударе";
            case "fps_counter"->"Счётчик кадров";
            case "coordinates"->"Координаты";
            case "armor_hud"->"Индикатор брони";
            case "direction_hud"->"Направление взгляда";
            case "keystrokes"->"Нажатия клавиш";
            case "ping_display"->"Задержка до сервера";
            case "biome_display"->"Название биома";
            case "local_clock"->"Местное время";
            case "hit_marker"->"Индикатор удара";
            case "target_hud"->"Информация о цели";
            case "death_animation"->"Анимация смерти";
            case "death_effects"->"Эффекты смерти";
            case "shahed_death_effect"->"Чёрный дрон при смерти";
            case "player_animations"->"Анимации игроков";
            case "pulse_watermark"->"Пульсация надписи";
            case "rainbow_crosshair"->"Радужный прицел";
            case "hit_sound"->"Звук удара";
            case "fullbright"->"Полная яркость";
            case "world_particles"->"Частицы мира";
            case "jump_circles"->"Круги при прыжке";
            case "nimbus"->"Нимб";
            case "reduced_weather"->"Уменьшение погоды";
            case "no_entity_shadows"->"Отключение теней";
            case "hitbox_highlight"->"Подсветка границ существа";
            case "fps_boost"->"Ускорение игры";
            case "killaura"->"Автоматическая атака";
            case "auto_sprint"->"Автоматический бег";
            case "auto_tool"->"Автовыбор инструмента";
            case "auto_jump"->"Автопрыжок";
            case "low_health_alert"->"Предупреждение о здоровье";
            case "low_food_alert"->"Предупреждение о голоде";
            case "durability_alert"->"Предупреждение о прочности";
            case "low_air_alert"->"Предупреждение о нехватке воздуха";
            case "void_warning"->"Предупреждение о пустоте";
            case "santa_hat"->"Новогодняя шапка";
            case "oversight_cape"->"Плащ OVERSIGHT";
            case "golden_crown"->"Золотая корона";
            case "server_info"->"Сведения о сервере";
            default->m.getName();
        };
    }
    private String moduleDescription(Module m){
        if(!ClientSettings.russian())return m.getDescription();
        return switch(m.getId()){
            case "watermark"->"Показывает название клиента на экране";
            case "dot_crosshair"->"Показывает точку в центре экрана";
            case "hit_color"->"Ненадолго подсвечивает цель после удара";
            case "fps_counter"->"Показывает количество кадров в секунду";
            case "coordinates"->"Показывает координаты игрока X, Y и Z";
            case "armor_hud"->"Показывает броню и её прочность";
            case "direction_hud"->"Показывает направление взгляда";
            case "keystrokes"->"Отображает нажатия клавиш движения";
            case "ping_display"->"Показывает задержку до сервера";
            case "biome_display"->"Показывает название текущего биома";
            case "local_clock"->"Показывает местное время компьютера";
            case "hit_marker"->"Показывает индикатор при атаке существа";
            case "target_hud"->"Показывает последнюю цель и её здоровье";
            case "death_animation"->"Показывает визуальную последовательность при смерти игрока";
            case "death_effects"->"Добавляет души, пыль и кольца частиц при смерти";
            case "shahed_death_effect"->"Чёрный дрон влетает в место смерти игрока";
            case "player_animations"->"Добавляет мягкие визуальные эффекты вокруг игроков";
            case "pulse_watermark"->"Плавно изменяет яркость надписи клиента";
            case "rainbow_crosshair"->"Плавно меняет цвет прицела";
            case "hit_sound"->"Воспроизводит звук при атаке существа";
            case "fullbright"->"Повышает яркость до максимума и возвращает прежнее значение после отключения";
            case "world_particles"->"Добавляет ненавязчивые частицы вокруг игрока";
            case "jump_circles"->"Создаёт кольцо частиц при отрыве от земли";
            case "nimbus"->"Создаёт декоративный ореол из частиц над игроком";
            case "reduced_weather"->"Уменьшает область отображения погоды";
            case "no_entity_shadows"->"Отключает тени существ";
            case "hitbox_highlight"->"Подсвечивает существо под прицелом";
            case "fps_boost"->"Снижает нагрузку: меньше частиц, без облаков и теней";
            case "killaura"->"Атакует ближайших видимых игроков и любых живых мобов в радиусе 3,2 блока";
            case "auto_sprint"->"Автоматически бежит при движении вперёд";
            case "auto_tool"->"Автоматически выбирает лучший инструмент из хотбара при добыче блока";
            case "auto_jump"->"Автоматически прыгает при движении вперёд";
            case "low_health_alert"->"Предупреждает, если здоровье опускается до 25 процентов";
            case "low_food_alert"->"Предупреждает, если уровень голода равен шести или ниже";
            case "durability_alert"->"Предупреждает, когда прочность экипированного предмета падает до 10 процентов";
            case "low_air_alert"->"Предупреждает, когда под водой остаётся мало воздуха";
            case "void_warning"->"Предупреждает, когда игрок приближается к нижней границе мира";
            case "santa_hat"->"Добавляет новогоднюю шапку моделям игроков";
            case "oversight_cape"->"Добавляет фирменный фиолетовый плащ";
            case "golden_crown"->"Добавляет золотую корону моделям игроков";
            case "server_info"->"Показывает название и адрес сервера";
            default->m.getDescription();
        };
    }
    private int visibleRows(){return Math.max(1,(H-90-30)/31);}

    @Override public boolean mouseScrolled(double mouseX,double mouseY,double horizontalAmount,double verticalAmount){
        mouseX=toUiX(mouseX);mouseY=toUiY(mouseY);
        if(!settings&&pulseSettings.isOpen()&&mouseX>=left+139&&mouseX<=left+W-8&&mouseY>=pulseSettings.panelTop(pulseAnchorY+28,top+50,top+H-26)&&mouseY<=pulseSettings.panelBottom(pulseAnchorY+28,top+50,top+H-26)){pulseSettings.scroll(verticalAmount,top+50,top+H-26);return true;}
        if(!settings&&mouseX>=left+132&&mouseX<=left+W&&mouseY>=top+85&&mouseY<=top+H-26){
            List<Module> list=visibleModules();
            int max=Math.max(0,list.size()-visibleRows());
            if(max>0){
                scrollOffset=Math.max(0,Math.min(max,scrollOffset-(int)Math.signum(verticalAmount)*3));
                return true;
            }
        }
        return super.mouseScrolled(mouseX,mouseY,horizontalAmount,verticalAmount);
    }
    @Override public boolean mouseClicked(MouseButtonEvent e,boolean doubleClick){
        double resizeMx=toUiX(e.x()),resizeMy=toUiY(e.y());
        if(e.button()==0&&resizeMx>=left+W-18&&resizeMx<=left+W&&resizeMy>=top+H-18&&resizeMy<=top+H){resizing=true;return true;}
        // Handle scale controls in raw screen coordinates. This avoids mismatches
        // between transformed drawing coordinates and Minecraft GUI mouse coordinates.
        if(e.button()==0 && settings){
            double rawX=e.x(),rawY=e.y();
            // Buttons are rendered at left + 143, +187 and +231.
            // Use those same transformed coordinates for mouse hit-testing.
            double minusLeft=screenX(left+143), minusRight=screenX(left+181);
            double plusLeft=screenX(left+187), plusRight=screenX(left+225);
            double resetLeft=screenX(left+231), resetRight=screenX(left+279);
            double buttonsTop=screenY(layoutY(top+468)), buttonsBottom=screenY(layoutY(top+487));
            if(rawY>=buttonsTop-5 && rawY<=buttonsBottom+5){
                if(rawX>=minusLeft-5 && rawX<=minusRight+5)ClientSettings.decreaseInterfaceScale();
                else if(rawX>=plusLeft-5 && rawX<=plusRight+5)ClientSettings.increaseInterfaceScale();
                else if(rawX>=resetLeft-5 && rawX<=resetRight+5)ClientSettings.resetInterfaceScale();
                else return true;
                clamp();
                return true;
            }
        }
        double mx=toUiX(e.x()),my=toUiY(e.y());
        if(e.button()==0 && !settings && pulseSettings.isOpen()) {
            if(pulseSettings.click(mx,my,left+139,pulseAnchorY+28,top+50,top+H-26))return true;
            pulseSettings.close();
        }
        if(e.button()==0 && !settings && dotSettingsOpen && category==Category.VISUALS) {
            int panelX=left+134,panelY=top+119;
            if(mx>=panelX-5 && mx<=left+W-8 && my>=panelY && my<=panelY+104) {
                if(my>=panelY+22 && my<panelY+42)ClientSettings.cycleDotCrosshairRadius();
                else if(my>=panelY+42 && my<panelY+61)ClientSettings.cycleDotCrosshairColor();
                else if(my>=panelY+61 && my<panelY+81)ClientSettings.toggleDotCrosshairGradient();
                else if(my>=panelY+81 && my<=panelY+104)ClientSettings.toggleDotCrosshairRainbowPulse();
                return true;
            }
            dotSettingsOpen=false;
        }
        if(e.button()==0){
            if(mx>=left&&mx<=left+W&&my>=top&&my<=top+42){dragging=true;offsetX=mx-left;offsetY=my-top;return true;}
            int cy=top+55;
            for(Category c:Category.values()){
                if(mx>=left+7&&mx<=left+SIDE-7&&my>=cy&&my<=cy+22){category=c;settings=false;dotSettingsOpen=false;pulseSettings.close();scrollOffset=0;if(search!=null)search.setValue("");return true;}
                cy+=25;
            }
            int sy=cy+5;
            if(mx>=left+7&&mx<=left+SIDE-7&&my>=sy&&my<=sy+23){settings=true;return true;}
            if(settings&&mx>=left+134&&mx<=left+W-10){
                if(my>=layoutY(top+57)&&my<=layoutY(top+79)){ClientSettings.toggleLanguage();clearWidgets();init();settings=true;return true;}
                if(my>=layoutY(top+84)&&my<=layoutY(top+105)){ClientSettings.cyclePanelColor();return true;}
                if(my>=layoutY(top+106)&&my<=layoutY(top+127)){ClientSettings.cyclePanelAlpha();return true;}
                if(my>=layoutY(top+128)&&my<=layoutY(top+149)){ClientSettings.cyclePanelStyle();return true;}
                if(my>=layoutY(top+150)&&my<=layoutY(top+171)){ClientSettings.cyclePanelRadius();return true;}
                if(my>=layoutY(top+172)&&my<=layoutY(top+193)){ClientSettings.cyclePanelAccent();return true;}
                if(my>=layoutY(top+217)&&my<=layoutY(top+243)){ClientSettings.cycleWatermarkColor();return true;}
                if(my>=layoutY(top+256)&&my<=layoutY(top+276)){ClientSettings.cycleAnimationSpeed();return true;}
                if(my>=layoutY(top+275)&&my<=layoutY(top+295)){ClientSettings.cycleAnimationSmoothness();return true;}
                if(my>=layoutY(top+294)&&my<=layoutY(top+314)){ClientSettings.cycleAnimationIntensity();return true;}
                if(my>=layoutY(top+326)&&my<=layoutY(top+344)){ClientSettings.cycleTrailStyle();return true;}
                if(my>=layoutY(top+345)&&my<=layoutY(top+363)){ClientSettings.cycleTrailWidth();return true;}
                if(my>=layoutY(top+364)&&my<=layoutY(top+382)){ClientSettings.cycleTrailColor();return true;}
                if(my>=layoutY(top+383)&&my<=layoutY(top+401)){ClientSettings.cyclePearlStyle();return true;}
                if(my>=layoutY(top+402)&&my<=layoutY(top+420)){ClientSettings.cyclePearlWidth();return true;}
                if(my>=layoutY(top+421)&&my<=layoutY(top+439)){ClientSettings.cyclePearlColor();return true;}
                if(my>=layoutY(top+468)&&my<=layoutY(top+488)){
                    if(mx>=left+143&&mx<=left+185)ClientSettings.decreaseInterfaceScale();
                    else if(mx>=left+187&&mx<=left+229)ClientSettings.increaseInterfaceScale();
                    else if(mx>=left+231&&mx<=left+283)ClientSettings.resetInterfaceScale();
                    else return true;
                    clamp();return true;
                }
            }else if(!settings){
                List<Module> list=visibleModules();
                int rows=visibleRows();
                scrollOffset=Math.max(0,Math.min(scrollOffset,Math.max(0,list.size()-rows)));
                if(mx>=left+132&&mx<=left+W-10&&my>=top+85&&my<=top+H-26){
                    int row=(int)((my-(top+90))/31);
                    int index=scrollOffset+row;
                    if(row>=0&&row<rows&&index<list.size()){Module selected=list.get(index);if(selected.getId().equals("dot_crosshair")&&mx>=left+W-48){dotSettingsOpen=!dotSettingsOpen;return true;}
                        if(selected.getId().startsWith("pulse_")){pulseAnchorY=top+90+(index-scrollOffset)*31;pulseSettings.toggle(selected.getId());return true;}
                        selected.toggle();return true;}
                }
            }
        }
        return super.mouseClicked(e,doubleClick);
    }

    @Override public boolean mouseDragged(MouseButtonEvent event,double dx,double dy){
        if(resizing&&event.button()==0){W=Math.max(360,(int)Math.round(toUiX(event.x())-left));H=Math.max(420,(int)Math.round(toUiY(event.y())-top));clamp();if(search!=null){float s=ClientSettings.interfaceScale();search.setWidth(Math.max(40,Math.round((W-151)*s)));}return true;}
        if(pulseSettings.drag(toUiX(event.x()),left+139))return true;
        if(dragging&&event.button()==0){left=(int)Math.round(toUiX(event.x())-offsetX);top=(int)Math.round(toUiY(event.y())-offsetY);clamp();
            if(search!=null){float s=ClientSettings.interfaceScale();search.setX(left+Math.round(139*s));search.setY(top+Math.round(51*s));search.setWidth(Math.max(40,Math.round((W-151)*s)));}
            return true;}
        return super.mouseDragged(event,dx,dy);
    }
    @Override public boolean mouseReleased(MouseButtonEvent event){
        if(event.button()==0&&pulseSettings.release())return true;
        if(event.button()==0&&resizing){resizing=false;ClientSettings.setPanelSize(W,H);ClientSettings.setPanelPosition(left,top);return true;}
        if(event.button()==0&&dragging){dragging=false;ClientSettings.setPanelPosition(left,top);return true;}
        return super.mouseReleased(event);
    }
    @Override public boolean keyPressed(KeyEvent event){
        int keyCode=event.key();
        if(keyCode==GLFW.GLFW_KEY_ESCAPE&&pulseSettings.isOpen()){pulseSettings.close();return true;}
        // Direct keyboard controls: - decreases, + (Shift+=) increases.
        if(keyCode==GLFW.GLFW_KEY_MINUS||keyCode==GLFW.GLFW_KEY_KP_SUBTRACT){
            ClientSettings.decreaseInterfaceScale();clamp();return true;
        }
        if(keyCode==GLFW.GLFW_KEY_EQUAL||keyCode==GLFW.GLFW_KEY_KP_ADD){
            ClientSettings.increaseInterfaceScale();clamp();return true;
        }
        // Ctrl+0 remains a quick reset to 100%.
        if((event.modifiers()&GLFW.GLFW_MOD_CONTROL)!=0
                &&(keyCode==GLFW.GLFW_KEY_0||keyCode==GLFW.GLFW_KEY_KP_0)){
            ClientSettings.resetInterfaceScale();clamp();return true;
        }
        return super.keyPressed(event);
    }
    @Override public boolean isPauseScreen(){return false;}
}
