package de.chessplugin.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.network.chat.Component;

public final class LoungeScreen extends Screen {
    private static final int BG=0xF0111725,PANEL=0xFF1B2638,ACCENT=0xFF69E0C1,CREAM=0xFFE9DCC5,INK=0xFF172331;
    LoungeScreen(){super(Component.literal("BlockChess • Chess Lounge"));}
    @Override public boolean isPauseScreen(){return false;}
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float delta){
        int w=width,h=height;g.fill(0,0,w,h,BG);g.fillGradient(0,0,w,h/2,0xFF172638,0x00172638);
        center(g,"✦  BLOCKCHESS  ✦",w/2,19,ACCENT);center(g,"THE PIXEL CHESS LOUNGE",w/2,36,0xFF9DAFC4);
        if(BlockChessClient.game.isEmpty()){
            int pw=360,px=(w-pw)/2,py=h/2-92;panel(g,px,py,pw,184);
            center(g,"A table for two",w/2,py+18,0xFFFFFFFF);center(g,"Invite a friend on this server",w/2,py+40,0xFFB7C7D9);
            button(g,px+24,py+72,pw-48,34,"✦  CREATE PRIVATE TABLE",ACCENT,INK);
            center(g,"Both players need BlockChess installed.",w/2,py+126,0xFF8293A8);center(g,"Invites and moves use server chat.",w/2,py+142,0xFF8293A8);
        } else {
            int cell=Math.max(28,Math.min(48,Math.min((h-120)/8,(w-330)/8))),bx=(w-280-8*cell)/2,by=(h-8*cell)/2;
            txt(g,"♔  WHITE  "+(BlockChessClient.white?"YOU":"FRIEND"),bx,by-34,0xFFF7EEDC);txt(g,"♚  BLACK  "+(BlockChessClient.white?"FRIEND":"YOU"),bx+8*cell-108,by-34,0xFFA8B5C5);
            for(int y=0;y<8;y++)for(int x=0;x<8;x++){
                int xx=bx+x*cell,yy=by+y*cell;g.fill(xx,yy,xx+cell-1,yy+cell-1,(x+y)%2==0?0xFFB9C9C4:0xFF375260);
                if(BlockChessClient.sx==x&&BlockChessClient.sy==y)g.fill(xx,yy,xx+cell-1,yy+cell-1,0x8876E8C6);
                for(int[] m:BlockChessClient.moves)if(m[0]==x&&m[1]==y){int d=BlockChessClient.board[y][x]=='.'?0xBFFFDEA0:0xBFFF726B;g.fill(xx+cell/2-6,yy+cell/2-6,xx+cell/2+6,yy+cell/2+6,d);}
                char p=BlockChessClient.board[y][x];if(p!='.'){
                    int color=Character.isUpperCase(p)?CREAM:INK;
                    // Render genuine vanilla 3D item models as pixel-built chess silhouettes.
                    g.item(new ItemStack(itemFor(p)),xx+cell/2-8,yy+cell/2-10);
                    String glyph=""+switch(Character.toLowerCase(p)){case 'k'->'♚';case 'q'->'♛';case 'r'->'♜';case 'b'->'♝';case 'n'->'♞';default->'♟';};center(g,glyph,xx+cell/2,yy+cell/2-5,color);
                }
            }
            for(int i=0;i<8;i++){center(g,""+(char)('a'+i),bx+i*cell+cell/2,by+8*cell+2,0xFFB7C7D9);txt(g,""+(8-i),bx-12,by+i*cell+cell/2-4,0xFFB7C7D9);}
            int rx=bx+8*cell+22,ry=by+16;panel(g,rx,ry,230,142);txt(g,"MATCH STATUS",rx+14,ry+14,ACCENT);txt(g,"vs  "+BlockChessClient.opponent,rx+14,ry+36,0xFFFFFFFF);
            txt(g,BlockChessClient.inviteReceived?"INVITE • ACCEPT BELOW":BlockChessClient.myTurn?"YOUR MOVE":"FRIEND'S MOVE",rx+14,ry+60,BlockChessClient.myTurn?ACCENT:0xFFFFCF85);
            txt(g,"Table  "+BlockChessClient.game,rx+14,ry+88,0xFF9DAFC4);txt(g,"3D voxel piece models",rx+14,ry+108,0xFF9DAFC4);
            if(BlockChessClient.inviteReceived)button(g,rx,ry+158,230,30,"ACCEPT INVITE",ACCENT,INK);else button(g,rx,ry+158,230,30,"LEAVE TABLE",0xFF34445A,0xFFFFFFFF);
        }
        center(g,"O  OPEN LOUNGE     ESC  CLOSE",w/2,h-18,0xFF71839A);super.extractRenderState(g,mx,my,delta);
    }
    private static net.minecraft.world.item.Item itemFor(char p){return switch(Character.toLowerCase(p)){case 'k'->Items.GOLDEN_SWORD;case 'q'->Items.AMETHYST_SHARD;case 'r'->Items.QUARTZ_BRICKS;case 'b'->Items.QUARTZ_PILLAR;case 'n'->Items.QUARTZ_STAIRS;default->Items.QUARTZ;};}
    private void panel(GuiGraphicsExtractor g,int x,int y,int w,int h){g.fill(x,y,x+w,y+h,PANEL);g.fill(x,y,x+w,y+2,ACCENT);}
    private void button(GuiGraphicsExtractor g,int x,int y,int w,int h,String s,int bg,int fg){g.fill(x,y,x+w,y+h,bg);center(g,s,x+w/2,y+(h-font.lineHeight)/2,fg);}
    private void txt(GuiGraphicsExtractor g,String s,int x,int y,int c){g.text(font,s,x,y,c);}
    private void center(GuiGraphicsExtractor g,String s,int x,int y,int c){g.text(font,s,x-font.width(s)/2,y,c);}
    @Override public boolean mouseClicked(MouseButtonEvent event,boolean doubleClick){double mx=event.x(),my=event.y();if(event.button()!=1)return super.mouseClicked(event,doubleClick);int w=width,h=height;
        if(BlockChessClient.game.isEmpty()){int px=(w-360)/2,py=h/2-92;if(mx>=px+24&&mx<=px+336&&my>=py+72&&my<=py+106){BlockChessClient.invite();}}
        else{int cell=Math.max(28,Math.min(48,Math.min((h-120)/8,(w-330)/8))),bx=(w-280-8*cell)/2,by=(h-8*cell)/2;int x=(int)(mx-bx)/cell,y=(int)(my-by)/cell;if(mx>=bx&&mx<bx+8*cell&&my>=by&&my<by+8*cell)BlockChessClient.click(x,y);
            int rx=bx+8*cell+22,ry=by+16;if(mx>=rx&&mx<=rx+230&&my>=ry+158&&my<=ry+188){if(BlockChessClient.inviteReceived)BlockChessClient.accept();else{BlockChessClient.game="";BlockChessClient.opponent="";}}}
        return true;
    }
}

