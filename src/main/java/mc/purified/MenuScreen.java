package mc.purified;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class MenuScreen extends Screen {
    private static final int BG=0xF014171D, PANEL=0xFF202630, LINE=0xFF52616B;
    private static final int ACCENT=0xFF8EF0B6, TEXT=0xFFE2E8EF, MUTED=0xFF9BA9B5;
    private int left,top,panelWidth,panelHeight,rowHeight;
    private String category="cheat";

    public MenuScreen(){super(Text.literal("purified-mc"));}
    @Override public boolean shouldPause(){return false;}

    @Override public void render(DrawContext ctx,int mouseX,int mouseY,float delta){
        ctx.fill(0,0,width,height,0x99000000);
        panelWidth=Math.min(560,width-16); panelHeight=Math.min(340,height-12);
        left=(width-panelWidth)/2; top=(height-panelHeight)/2;
        ctx.fill(left,top,left+panelWidth,top+panelHeight,BG);
        ctx.drawBorder(left,top,panelWidth,panelHeight,LINE);
        ctx.fill(left+1,top+1,left+panelWidth-1,top+25,PANEL);
        ctx.drawTextWithShadow(textRenderer,"purified-mc // client",left+9,top+8,ACCENT);
        ctx.drawTextWithShadow(textRenderer,category.equals("cheat")?"CHEATS 40":"QOL 33",left+panelWidth-82,top+8,MUTED);
        tab(ctx,"cheat",8,mouseX,mouseY); tab(ctx,"qol",92,mouseX,mouseY);
        int count=category.equals("cheat")?40:33;
        int rows=(count+1)/2; rowHeight=Math.max(12,Math.min(17,(panelHeight-72)/rows));
        for(int j=0;j<count;j++){
            int col=j/rows,row=j%rows;
            int x=left+10+col*((panelWidth-20)/2), y=top+52+row*rowHeight;
            int index=indexOf(j);
            boolean hover=mouseX>=x-4&&mouseX<x+(panelWidth-20)/2-4&&mouseY>=y&&mouseY<y+rowHeight;
            if(hover)ctx.fill(x-4,y-1,x+(panelWidth-20)/2-5,y+rowHeight-1,PANEL);
            boolean on=Client.enabled(index);
            ctx.drawTextWithShadow(textRenderer,(on?"[on] ":"[off] ")+Modules.ALL[index].name(),x,y+1,on?ACCENT:TEXT);
        }
        ctx.drawTextWithShadow(textRenderer,"click module to toggle | right shift / r+s | esc",left+9,top+panelHeight-15,MUTED);
    }

    private int indexOf(int j){
        return category.equals("cheat") ? (j<29?j:53+j-29) : (j<24?29+j:64+j-24);
    }

    private void tab(DrawContext ctx,String name,int offset,int mx,int my){
        int x=left+offset,y=top+29;
        ctx.fill(x,y,x+78,y+17,category.equals(name)?0xFF345644:PANEL);
        ctx.drawTextWithShadow(textRenderer,name,x+6,y+4,category.equals(name)?ACCENT:TEXT);
    }

    @Override public boolean mouseClicked(double x,double y,int button){
        if(button!=0)return super.mouseClicked(x,y,button);
        if(x>=left+8&&x<left+86&&y>=top+29&&y<top+46){category="cheat";return true;}
        if(x>=left+92&&x<left+170&&y>=top+29&&y<top+46){category="qol";return true;}
        int count=category.equals("cheat")?40:33;
        int rows=(count+1)/2;
        if(y>=top+52&&y<top+52+rows*rowHeight&&x>=left+5&&x<left+panelWidth-5){
            int col=x<left+10+(panelWidth-20)/2?0:1;
            int row=(int)((y-top-52)/rowHeight), indexInList=col*rows+row;
            if(indexInList<count){Client.toggle(indexOf(indexInList));return true;}
        }
        return super.mouseClicked(x,y,button);
    }
}