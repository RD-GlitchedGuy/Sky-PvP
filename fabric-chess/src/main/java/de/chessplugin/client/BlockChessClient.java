package de.chessplugin.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import java.util.*;

public final class BlockChessClient implements ClientModInitializer {
    static final Minecraft MC = Minecraft.getInstance();
    static final String PREFIX = "!BC263!";
    static final String[] START = {"rnbqkbnr","pppppppp","........","........","........","........","PPPPPPPP","RNBQKBNR"};
    static char[][] board = new char[8][8];
    static String game = "", opponent = "";
    static boolean white = true, myTurn = true, inviteReceived = false;
    static int sx = -1, sy = -1;
    static List<int[]> moves = List.of();
    private KeyMapping openKey;

    @Override public void onInitializeClient() {
        openKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.blockchess.open", GLFW.GLFW_KEY_O, "category.blockchess"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> { while (openKey.consumeClick()) if (client.screen == null) client.setScreen(new LoungeScreen()); });
        ClientReceiveMessageEvents.ALLOW_CHAT.register((message, signed, sender, bound, time) -> {
            String text = message.getString();
            if (!text.startsWith(PREFIX)) return true;
            receive(text.substring(PREFIX.length()), sender == null ? "?" : sender.getName());
            return false;
        });
        reset();
    }
    static void reset() { for (int y=0;y<8;y++) board[y]=START[y].toCharArray(); sx=sy=-1; moves=List.of(); }
    static void send(String body) { if (MC.player != null) MC.player.connection.sendChat(PREFIX + body); }
    static void invite() { game=UUID.randomUUID().toString().substring(0,8); white=true; myTurn=true; inviteReceived=false; opponent="Warte auf Mitspieler …"; reset(); send("INV|"+game+"|"+MC.getInstance().getUser().getName()); }
    static void accept() { if (game.isEmpty()) return; white=false; myTurn=false; inviteReceived=false; send("ACC|"+game+"|"+MC.getInstance().getUser().getName()); }
    static void receive(String data,String sender) {
        String[] p=data.split("\\|",5);
        try {
            switch(p[0]) {
                case "INV" -> { if(p.length<3||MC.player==null||p[2].equals(MC.getInstance().getUser().getName())) return; game=p[1];opponent=p[2];white=false;myTurn=false;inviteReceived=true;reset();MC.execute(()->MC.setScreen(new LoungeScreen())); }
                case "ACC" -> { if(p.length>=3&&p[1].equals(game)&&white){opponent=p[2];myTurn=true;inviteReceived=false;notify("✨ "+opponent+" joined the table. White moves first.");} }
                case "MOVE" -> { if(p.length>=5&&p[1].equals(game)){int fx=Integer.parseInt(p[2]),fy=Integer.parseInt(p[3]),tx=Integer.parseInt(p[4].substring(0,1)),ty=Integer.parseInt(p[4].substring(1,2));if(valid(fx,fy)&&valid(tx,ty)){board[ty][tx]=board[fy][fx];board[fy][fx]='.';myTurn=true;sx=sy=-1;moves=List.of();}} }
            }
        } catch(Exception ignored) { }
    }
    static void notify(String s){if(MC.player!=null)MC.player.displayClientMessage(Component.literal(s),false);}
    static boolean mine(char c){return c!='.'&&Character.isUpperCase(c)==white;}
    static void click(int x,int y){char c=board[y][x];if(game.isEmpty()||opponent.isEmpty()||opponent.startsWith("Warte")||inviteReceived||!myTurn)return;
        if(sx>=0&&moves.stream().anyMatch(m->m[0]==x&&m[1]==y)){char piece=board[sy][sx];board[y][x]=piece;board[sy][sx]='.';if(Character.toLowerCase(piece)=='p'&&(y==0||y==7))board[y][x]=white?'Q':'q';send("MOVE|"+game+"|"+sx+"|"+sy+"|"+x+y);myTurn=false;sx=sy=-1;moves=List.of();return;}
        if(mine(c)){sx=x;sy=y;moves=legal(x,y);}
    }
    static List<int[]> legal(int x,int y){char p=board[y][x];int d=Character.isUpperCase(p)?-1:1;List<int[]> out=new ArrayList<>();char t=Character.toLowerCase(p);
        if(t=='p'){if(valid(x,y+d)&&board[y+d][x]=='.'){out.add(new int[]{x,y+d});if(y==(d<0?6:1)&&board[y+2*d][x]=='.')out.add(new int[]{x,y+2*d});}for(int dx:new int[]{-1,1})if(valid(x+dx,y+d)&&board[y+d][x+dx]!='.'&&!mine(board[y+d][x+dx]))out.add(new int[]{x+dx,y+d});return out;}
        int[][] dirs=switch(t){case 'n'->new int[][]{{1,2},{2,1},{-1,2},{-2,1},{1,-2},{2,-1},{-1,-2},{-2,-1}};case 'k'->new int[][]{{1,0},{-1,0},{0,1},{0,-1},{1,1},{1,-1},{-1,1},{-1,-1}};case 'r'->new int[][]{{1,0},{-1,0},{0,1},{0,-1}};case 'b'->new int[][]{{1,1},{1,-1},{-1,1},{-1,-1}};default->new int[][]{{1,0},{-1,0},{0,1},{0,-1},{1,1},{1,-1},{-1,1},{-1,-1}};};
        for(int[] v:dirs){int a=x+v[0],b=y+v[1];while(valid(a,b)){if(board[b][a]=='.')out.add(new int[]{a,b});else{if(!mine(board[b][a]))out.add(new int[]{a,b});break;}if(t=='n'||t=='k')break;a+=v[0];b+=v[1];}}return out;
    }
    static boolean valid(int x,int y){return x>=0&&x<8&&y>=0&&y<8;}
}

