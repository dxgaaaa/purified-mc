package mc.purified;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexRendering;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.util.math.Box;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.Blocks;

public final class Features {
    private static final List<BlockPos> ores = new ArrayList<>();
    private static final List<String> marked = new ArrayList<>();
    private static final List<BlockPos> markedPositions = new ArrayList<>();
    private static int scanTicks, fishDelay;
    private static boolean hadBobber, reelSent, autoWalkApplied;
    private static double oldGamma = Double.NaN;
    private Features() {}

    public static void tick(MinecraftClient c) {
        if (c.player == null || c.world == null) { ores.clear(); marked.clear(); markedPositions.clear(); return; }
        var p=c.player;
        if (Client.enabled(0)) p.setSprinting(p.input.movementForward > 0 && !p.isSneaking());
        if (Client.enabled(1) && p.isOnGround() && p.input.movementForward > 0) p.jump();
        if (Client.enabled(2)) p.fallDistance=0;
        if (Client.enabled(3)) { if (Double.isNaN(oldGamma)) oldGamma=c.options.getGamma().getValue(); c.options.getGamma().setValue(16.0); }
        else if (!Double.isNaN(oldGamma)) { c.options.getGamma().setValue(oldGamma); oldGamma=Double.NaN; }
        if (Client.enabled(4) && p.getHungerManager().getFoodLevel() <= 15 && c.interactionManager != null && p.age%30==0) {
            Hand h = edible(p.getMainHandStack()) ? Hand.MAIN_HAND : edible(p.getOffHandStack()) ? Hand.OFF_HAND : null;
            if (h != null) c.interactionManager.interactItem(p,h);
        }
        if (Client.enabled(5) && c.crosshairTarget instanceof BlockHitResult hit) {
            var state=c.world.getBlockState(hit.getBlockPos());
            int best=p.getInventory().selectedSlot; float speed=1.0f;
            for(int i=0;i<9;i++){ float s=p.getInventory().getStack(i).getMiningSpeedMultiplier(state); if(s>speed){speed=s;best=i;} }
            p.getInventory().selectedSlot=best;
        }
        if (Client.enabled(6) && c.crosshairTarget instanceof EntityHitResult hit && c.interactionManager!=null && p.getAttackCooldownProgress(0.5f)>=1.0f) {
            c.interactionManager.attackEntity(p,hit.getEntity()); p.resetLastAttackedTicks();
        }
        if (Client.enabled(7) && p.getHealth() <= 8.0F && p.getOffHandStack().isOf(Items.SHIELD)
                && !p.isUsingItem() && c.interactionManager!=null) c.interactionManager.interactItem(p,Hand.OFF_HAND);
        if (Client.enabled(8) && p.isOnFire()) p.extinguish();
        if (Client.enabled(25) && p.isDead() && c.getNetworkHandler()!=null) p.requestRespawn();
        if (Client.enabled(26) && p.isTouchingWater()) p.setSprinting(true);
        if (Client.enabled(27) && c.crosshairTarget instanceof EntityHitResult && p.getAttackCooldownProgress(0.5f)>=1.0f) {
            int best=p.getInventory().selectedSlot; int rank=weaponRank(p.getInventory().getStack(best));
            for(int i=0;i<9;i++){ int r=weaponRank(p.getInventory().getStack(i)); if(r>rank){rank=r;best=i;} }
            p.getInventory().selectedSlot=best;
        }
        if (Client.enabled(28)) { c.options.forwardKey.setPressed(true); autoWalkApplied=true; }
        else if (autoWalkApplied) { c.options.forwardKey.setPressed(false); autoWalkApplied=false; }

        if (Client.enabled(23) || anyBlockEsp()) {
            if (++scanTicks >= 15) { scanTicks=0; scan(c); }
        } else { ores.clear(); marked.clear(); }
        if (Client.enabled(24)) fish(c); else { hadBobber=false; reelSent=false; fishDelay=0; }
    }

    private static int weaponRank(ItemStack s) {
        if(s.isOf(Items.NETHERITE_SWORD))return 6;
        if(s.isOf(Items.DIAMOND_SWORD))return 5;
        if(s.isOf(Items.IRON_SWORD))return 4;
        if(s.isOf(Items.GOLDEN_SWORD))return 3;
        if(s.isOf(Items.STONE_SWORD))return 2;
        if(s.isOf(Items.WOODEN_SWORD))return 1;
        return 0;
    }

    private static boolean edible(ItemStack s) {
        return s.isOf(Items.BREAD)||s.isOf(Items.COOKED_BEEF)||s.isOf(Items.COOKED_PORKCHOP)
            ||s.isOf(Items.COOKED_CHICKEN)||s.isOf(Items.COOKED_MUTTON)||s.isOf(Items.COOKED_COD)
            ||s.isOf(Items.COOKED_SALMON)||s.isOf(Items.BAKED_POTATO)||s.isOf(Items.GOLDEN_CARROT)
            ||s.isOf(Items.APPLE)||s.isOf(Items.GOLDEN_APPLE);
    }

    private static void fish(MinecraftClient c) {
        if(c.interactionManager==null||c.currentScreen!=null)return;
        Hand hand=c.player.getMainHandStack().isOf(Items.FISHING_ROD)?Hand.MAIN_HAND:
            c.player.getOffHandStack().isOf(Items.FISHING_ROD)?Hand.OFF_HAND:null;
        if(hand==null)return;
        FishingBobberEntity bobber=null;
        for(Entity e:c.world.getEntities()) if(e instanceof FishingBobberEntity b && b.getOwner()==c.player){bobber=b;break;}
        if(bobber!=null){
            hadBobber=true;
            if(!reelSent && (bobber.getHookedEntity()!=null || bobber.getVelocity().y < -0.18)){
                c.interactionManager.interactItem(c.player,hand); reelSent=true;
            }
        } else {
            if(hadBobber){hadBobber=false;reelSent=false;fishDelay=8;}
            if(fishDelay>0 && --fishDelay==0)c.interactionManager.interactItem(c.player,hand);
            if(!hadBobber && fishDelay==0 && c.player.age%40==0)c.interactionManager.interactItem(c.player,hand);
        }
    }

    private static boolean anyBlockEsp(){ for(int i=16;i<=21;i++)if(Client.enabled(i))return true; for(int i=53;i<64;i++)if(Client.enabled(i))return true; return false; }
    private static void scan(MinecraftClient c) {
        ores.clear(); marked.clear(); markedPositions.clear();
        BlockPos p=c.player.getBlockPos();
        BlockPos.Mutable m=new BlockPos.Mutable();
        for(int x=p.getX()-12;x<=p.getX()+12;x++)for(int y=p.getY()-8;y<=p.getY()+8;y++)for(int z=p.getZ()-12;z<=p.getZ()+12;z++){
            m.set(x,y,z); var s=c.world.getBlockState(m);
            if(Client.enabled(23) && (s.isOf(Blocks.DIAMOND_ORE)||s.isOf(Blocks.DEEPSLATE_DIAMOND_ORE)
                ||s.isOf(Blocks.EMERALD_ORE)||s.isOf(Blocks.DEEPSLATE_EMERALD_ORE)
                ||s.isOf(Blocks.GOLD_ORE)||s.isOf(Blocks.DEEPSLATE_GOLD_ORE)
                ||s.isOf(Blocks.IRON_ORE)||s.isOf(Blocks.DEEPSLATE_IRON_ORE)
                ||s.isOf(Blocks.REDSTONE_ORE)||s.isOf(Blocks.DEEPSLATE_REDSTONE_ORE)
                ||s.isOf(Blocks.LAPIS_ORE)||s.isOf(Blocks.DEEPSLATE_LAPIS_ORE)
                ||s.isOf(Blocks.COPPER_ORE)||s.isOf(Blocks.DEEPSLATE_COPPER_ORE)
                ||s.isOf(Blocks.COAL_ORE)||s.isOf(Blocks.DEEPSLATE_COAL_ORE)||s.isOf(Blocks.ANCIENT_DEBRIS)||s.isOf(Blocks.NETHER_QUARTZ_ORE)||s.isOf(Blocks.NETHER_GOLD_ORE))) ores.add(m.toImmutable());
            String name=s.getBlock().getName().getString().toLowerCase(java.util.Locale.ROOT);
            boolean mark=(Client.enabled(53)&&s.isOf(Blocks.OBSIDIAN))
                ||(Client.enabled(54)&&s.isOf(Blocks.BEDROCK))||(Client.enabled(55)&&s.isOf(Blocks.CLAY))
                ||(Client.enabled(56)&&(s.isOf(Blocks.SAND)||s.isOf(Blocks.RED_SAND)))
                ||(Client.enabled(57)&&s.isOf(Blocks.GRAVEL))
                ||(Client.enabled(58)&&(s.isOf(Blocks.ICE)||s.isOf(Blocks.PACKED_ICE)||s.isOf(Blocks.BLUE_ICE)))
                ||(Client.enabled(59)&&s.isOf(Blocks.SLIME_BLOCK))||(Client.enabled(60)&&s.isOf(Blocks.HONEY_BLOCK))
                ||(Client.enabled(61)&&s.isOf(Blocks.BEACON))
                ||(Client.enabled(62)&&(s.isOf(Blocks.FURNACE)||s.isOf(Blocks.BLAST_FURNACE)||s.isOf(Blocks.SMOKER)))
                ||(Client.enabled(63)&&s.isOf(Blocks.HOPPER))||(Client.enabled(16)&&(s.isOf(Blocks.CHEST)||s.isOf(Blocks.TRAPPED_CHEST)))
                ||(Client.enabled(17)&&s.isOf(Blocks.SPAWNER))||(Client.enabled(18)&&s.isOf(Blocks.ENDER_CHEST))
                ||(Client.enabled(19)&&name.contains("bed"))||(Client.enabled(20)&&(s.isOf(Blocks.NETHER_PORTAL)||s.isOf(Blocks.END_PORTAL)))
                ||(Client.enabled(21)&&name.contains("shulker_box"));
            if(mark){marked.add(name+" "+x+" "+y+" "+z);markedPositions.add(m.toImmutable());}
        }
    }

    public static void draw(DrawContext ctx, MinecraftClient c) {
        if(c.player==null||c.world==null||c.options.hudHidden)return;
        int y=8;
        if(Client.enabled(9)||Client.enabled(10)||Client.enabled(11)||Client.enabled(12)||Client.enabled(13)||Client.enabled(14)||Client.enabled(15)||Client.enabled(22)){
            for(Entity e:c.world.getEntities()){
                if(e==c.player||(!e.isAlive() && !(e instanceof PlayerEntity))||e.squaredDistanceTo(c.player)>64*64)continue;
                boolean match=Client.enabled(22)||(e instanceof PlayerEntity&&Client.enabled(9))
                    ||(e instanceof LivingEntity&&!(e instanceof PlayerEntity)&&Client.enabled(10))
                    ||(e instanceof ItemEntity&&Client.enabled(11)) || Client.enabled(12)
                    || Client.enabled(13) || Client.enabled(14) || Client.enabled(15);
                if(!match)continue;
                String label=(Client.enabled(12)?"→ ":"")+e.getName().getString();
                if(Client.enabled(14)&&e instanceof LivingEntity l)label+=" "+String.format(java.util.Locale.ROOT,"%.1f hp",l.getHealth());
                if(Client.enabled(15))label+=" "+String.format(java.util.Locale.ROOT,"%.1fm",e.distanceTo(c.player));
                ctx.drawTextWithShadow(c.textRenderer,label,6,y,0xFF55DDEE); y+=10;
                if(y>c.getWindow().getScaledHeight()-12)break;
            }
        }
        if(Client.enabled(23))for(BlockPos pos:ores){ctx.drawTextWithShadow(c.textRenderer,"ore "+pos.getX()+" "+pos.getY()+" "+pos.getZ(),6,y,oreColor(c.world.getBlockState(pos).getBlock()));y+=10;if(y>c.getWindow().getScaledHeight()-12)break;}
        if(anyBlockEsp())for(String s:marked){ctx.drawTextWithShadow(c.textRenderer,s,6,y,0xFFB58CFF);y+=10;if(y>c.getWindow().getScaledHeight()-12)break;}
    }

    private static int oreColor(net.minecraft.block.Block b) {
        if(b==Blocks.DIAMOND_ORE||b==Blocks.DEEPSLATE_DIAMOND_ORE)return 0xFF55DDFF;
        if(b==Blocks.EMERALD_ORE||b==Blocks.DEEPSLATE_EMERALD_ORE)return 0xFF35E879;
        if(b==Blocks.REDSTONE_ORE||b==Blocks.DEEPSLATE_REDSTONE_ORE)return 0xFFFF4545;
        if(b==Blocks.LAPIS_ORE||b==Blocks.DEEPSLATE_LAPIS_ORE)return 0xFF426BFF;
        if(b==Blocks.GOLD_ORE||b==Blocks.DEEPSLATE_GOLD_ORE||b==Blocks.NETHER_GOLD_ORE)return 0xFFFFD34E;
        if(b==Blocks.IRON_ORE||b==Blocks.DEEPSLATE_IRON_ORE)return 0xFFD9B49C;
        if(b==Blocks.COPPER_ORE||b==Blocks.DEEPSLATE_COPPER_ORE)return 0xFFED8954;
        if(b==Blocks.COAL_ORE||b==Blocks.DEEPSLATE_COAL_ORE)return 0xFF777777;
        if(b==Blocks.NETHER_QUARTZ_ORE)return 0xFFF4E8DD;
        return 0xFFAA705A;
    }

    public static void renderWorld(WorldRenderContext context) {
        MinecraftClient c=MinecraftClient.getInstance();
        if(c.player==null||c.world==null||context.matrixStack()==null||context.consumers()==null)return;
        var camera=context.camera().getPos();
        var matrices=context.matrixStack();
        VertexConsumer lines=context.consumers().getBuffer(RenderLayer.getLines());
        for(Entity e:c.world.getEntities()){
            if(e==c.player||(!e.isAlive() && !(e instanceof PlayerEntity))||e.squaredDistanceTo(c.player)>64*64)continue;
            boolean match=Client.enabled(22)||(e instanceof PlayerEntity&&Client.enabled(9))
                ||(e instanceof LivingEntity&&!(e instanceof PlayerEntity)&&Client.enabled(10))
                ||(e instanceof ItemEntity&&Client.enabled(11))||Client.enabled(12)
                ||Client.enabled(13)||Client.enabled(14)||Client.enabled(15);
            if(!match)continue;
            float red=e instanceof PlayerEntity?0.20f:e instanceof LivingEntity?1.0f:0.72f;
            float green=e instanceof PlayerEntity?0.82f:0.58f;
            float blue=e instanceof PlayerEntity?0.95f:0.25f;
            Box box=e.getBoundingBox().offset(-camera.x,-camera.y,-camera.z);
            VertexRendering.drawBox(matrices,lines,box,red,green,blue,1.0f);
        }
        if(Client.enabled(23))for(BlockPos pos:ores){
            Box box=new Box(pos).offset(-camera.x,-camera.y,-camera.z);
            int color=oreColor(c.world.getBlockState(pos).getBlock());
            VertexRendering.drawBox(matrices,lines,box,((color>>16)&255)/255f,((color>>8)&255)/255f,(color&255)/255f,1.0f);
        }
        if(anyBlockEsp())for(BlockPos pos:markedPositions){
            Box box=new Box(pos).offset(-camera.x,-camera.y,-camera.z);
            VertexRendering.drawBox(matrices,lines,box,0.70f,0.55f,1.0f,1.0f);
        }
    }

}
