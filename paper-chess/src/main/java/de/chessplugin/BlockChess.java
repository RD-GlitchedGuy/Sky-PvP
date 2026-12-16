package de.chessplugin;

import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;
import java.util.*;

public final class BlockChess extends JavaPlugin implements Listener, CommandExecutor {
    private Game game;
    private static final String FILES="abcdefgh";
    @Override public void onEnable(){getServer().getPluginManager().registerEvents(this,this);Objects.requireNonNull(getCommand("chess")).setExecutor(this);}

    @Override public boolean onCommand(CommandSender sender,Command cmd,String label,String[] args){
        if(args.length==0){sender.sendMessage("§6/"+label+" create | join | leave | reset");return true;}
        switch(args[0].toLowerCase(Locale.ROOT)){
            case "create" -> {if(!(sender instanceof Player p)){sender.sendMessage("Players only.");return true;}if(game!=null)game.restore();game=new Game(p.getLocation().getBlock().getLocation());game.build();p.sendMessage("§aSchachbrett erstellt. Nutze §e/"+label+" join §azum Mitspielen.");}
            case "join" -> {if(game==null)sender.sendMessage("§cErstelle zuerst ein Brett: /"+label+" create");else if(sender instanceof Player p)game.join(p);}
            case "leave" -> {if(sender instanceof Player p && game!=null)game.leave(p);}
            case "reset" -> {if(game==null)sender.sendMessage("§cKein aktives Brett.");else if(sender instanceof Player p && (p.hasPermission("blockchess.admin")||game.white!=null&&game.white.equals(p.getUniqueId()))){game.restore();game.build();p.sendMessage("§aNeue Partie gestartet.");}else sender.sendMessage("§cNur der Ersteller oder ein Admin kann zurücksetzen.");}
            default -> sender.sendMessage("§6/"+label+" create | join | leave | reset");
        }return true;
    }
    @EventHandler(ignoreCancelled=true) public void click(PlayerInteractEvent e){if(game==null||e.getHand()!=EquipmentSlot.HAND||!(e.getAction()==Action.RIGHT_CLICK_BLOCK)||e.getClickedBlock()==null)return;Location l=e.getClickedBlock().getLocation();if(!l.getWorld().equals(game.base.getWorld()))return;int x=l.getBlockX()-game.base.getBlockX()-1,y=l.getBlockZ()-game.base.getBlockZ()-1;if(x<0||x>7||y<0||y>7)return;if(!game.contains(l.getBlock()))return;e.setCancelled(true);game.click(e.getPlayer(),x,y);}

    enum C { W,B; C other(){return this==W?B:W;} String label(){return this==W?"Weiß":"Schwarz";} }
    enum T { P,N,B,R,Q,K }
    record Piece(T t,C c) { String mark(){return switch(t){case P->"♟";case N->"♞";case B->"♝";case R->"♜";case Q->"♛";case K->"♚";};} }
    record Pos(int x,int y){}
    final class Game {
        final Location base; final Map<Pos,Piece> board=new HashMap<>();final Map<Block,Material> old=new HashMap<>();final Set<UUID> spectators=new HashSet<>();UUID white,black,turn;Pos selected;final Set<Pos> markers=new HashSet<>();
        Game(Location at){base=at.getBlock().getLocation();}
        boolean contains(Block b){return b.getX()>base.getBlockX()&&b.getX()<base.getBlockX()+9&&b.getZ()>base.getBlockZ()&&b.getZ()<base.getBlockZ()+9;}
        void set(Block b,Material m){old.putIfAbsent(b,b.getType());b.setType(m,false);}
        void build(){board.clear();for(int y=0;y<8;y++)for(int x=0;x<8;x++){
            Material tile=(x+y)%2==0?Material.SMOOTH_QUARTZ:Material.MOSS_BLOCK;set(block(x,y,0),tile);
        }for(int i=0;i<8;i++){board.put(new Pos(i,1),new Piece(T.P,C.W));board.put(new Pos(i,6),new Piece(T.P,C.B));}
            T[] back={T.R,T.N,T.B,T.Q,T.K,T.B,T.N,T.R};for(int i=0;i<8;i++){board.put(new Pos(i,0),new Piece(back[i],C.W));board.put(new Pos(i,7),new Piece(back[i],C.B));}draw();
        }
        Block block(int x,int y,int z){return base.getWorld().getBlockAt(base.getBlockX()+1+x,base.getBlockY()+z,base.getBlockZ()+1+y);}
        Material pieceMat(Piece p){return p.c==C.W?switch(p.t){case P->Material.QUARTZ;case N->Material.QUARTZ_STAIRS;case B->Material.QUARTZ_PILLAR;case R->Material.QUARTZ_BRICKS;case Q->Material.CHISELED_QUARTZ_BLOCK;case K->Material.QUARTZ_BLOCK;}:switch(p.t){case P->Material.DEEPSLATE;case N->Material.POLISHED_DEEPSLATE;case B->Material.POLISHED_DEEPSLATE;case R->Material.DEEPSLATE_BRICKS;case Q->Material.CHISELED_DEEPSLATE;case K->Material.DEEPSLATE_TILES;};}
        void draw(){for(int y=0;y<8;y++)for(int x=0;x<8;x++){Block body=block(x,y,1),top=block(x,y,2);set(body,Material.AIR);set(top,Material.AIR);Piece p=board.get(new Pos(x,y));if(p!=null){set(body,pieceMat(p));if(p.t==T.K||p.t==T.Q)set(top,p.c==C.W?Material.GOLD_BLOCK:Material.COPPER_BLOCK);}}
            for(Pos p:markers)set(block(p.x,p.y,1),board.containsKey(p)?Material.REDSTONE_BLOCK:Material.EMERALD_BLOCK);
        }
        void join(Player p){if(white==null){white=p.getUniqueId();turn=white;p.sendMessage("§fDu spielst Weiß.");}else if(black==null&&!white.equals(p.getUniqueId())){black=p.getUniqueId();p.sendMessage("§8Du spielst Schwarz.");}else{p.sendMessage("§ePartieplätze sind belegt.");return;}spectators.add(p.getUniqueId());announce("§7"+p.getName()+" ist beigetreten.");}
        void leave(Player p){if(spectators.remove(p.getUniqueId())){if(p.getUniqueId().equals(white))white=null;if(p.getUniqueId().equals(black))black=null;p.sendMessage("§7Du hast die Partie verlassen.");}}
        void announce(String s){for(UUID id:spectators){Player p=Bukkit.getPlayer(id);if(p!=null)p.sendMessage(s);}}
        void click(Player p,int x,int y){UUID id=p.getUniqueId();if(!id.equals(white)&&!id.equals(black)){p.sendMessage("§cNutze /chess join zum Mitspielen.");return;}if(white==null||black==null){p.sendMessage("§eWarte, bis beide Spieler /chess join genutzt haben.");return;}if(!id.equals(turn)){p.sendMessage("§eDer andere Spieler ist am Zug.");return;}Pos at=new Pos(x,y);Piece q=board.get(at);
            if(selected!=null&&moves(selected).contains(at)){move(selected,at);selected=null;markers.clear();draw();turn=id.equals(white)?black:white;announce("§6"+(turn==null?"Nächster Spieler":playerName(turn))+" ist am Zug.");return;}
            if(q!=null&&q.c==(id.equals(white)?C.W:C.B)){selected=at;markers.clear();markers.addAll(moves(at));draw();p.sendMessage("§aMögliche Züge sind grün markiert; Schlagen rot.");}else{selected=null;markers.clear();draw();}
        }
        String playerName(UUID id){Player p=Bukkit.getPlayer(id);return p==null?"Spieler":p.getName();}
        List<Pos> moves(Pos p){Piece a=board.get(p);List<Pos> out=new ArrayList<>();int[][] dirs=switch(a.t){case R->new int[][]{{1,0},{-1,0},{0,1},{0,-1}};case B->new int[][]{{1,1},{1,-1},{-1,1},{-1,-1}};case Q->new int[][]{{1,0},{-1,0},{0,1},{0,-1},{1,1},{1,-1},{-1,1},{-1,-1}};case K->new int[][]{{1,0},{-1,0},{0,1},{0,-1},{1,1},{1,-1},{-1,1},{-1,-1}};case N->new int[][]{{1,2},{2,1},{-1,2},{-2,1},{1,-2},{2,-1},{-1,-2},{-2,-1}};case P->new int[][]{{0,a.c==C.W?1:-1},{1,a.c==C.W?1:-1},{-1,a.c==C.W?1:-1}};};
            if(a.t==T.P){int d=a.c==C.W?1:-1;Pos one=new Pos(p.x,p.y+d);if(valid(one)&&!board.containsKey(one)){out.add(one);Pos two=new Pos(p.x,p.y+2*d);if((p.y==(a.c==C.W?1:6))&&!board.containsKey(two))out.add(two);}for(int dx:new int[]{-1,1}){Pos z=new Pos(p.x+dx,p.y+d);if(valid(z)&&board.containsKey(z)&&board.get(z).c!=a.c)out.add(z);}return out;}
            for(int[] d:dirs){int x=p.x+d[0],y=p.y+d[1];while(valid(new Pos(x,y))){Pos z=new Pos(x,y);Piece b=board.get(z);if(b==null)out.add(z);else{if(b.c!=a.c)out.add(z);break;}if(a.t==T.K||a.t==T.N)break;x+=d[0];y+=d[1];}}return out;
        }
        boolean valid(Pos p){return p.x>=0&&p.x<8&&p.y>=0&&p.y<8;}
        void move(Pos a,Pos b){Piece p=board.remove(a);board.put(b,p);if(p.t==T.P&&(b.y==0||b.y==7))board.put(b,new Piece(T.Q,p.c));}
        void restore(){for(var e:old.entrySet())e.getKey().setType(e.getValue(),false);old.clear();}
    }
}

