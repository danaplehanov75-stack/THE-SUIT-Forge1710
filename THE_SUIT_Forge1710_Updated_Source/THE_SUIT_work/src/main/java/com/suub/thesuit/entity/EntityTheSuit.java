package com.suub.thesuit.entity;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

public class EntityTheSuit extends EntityCreature {
    public static final int FRIENDLY = 0;
    public static final int WARNING = 1;
    public static final int HORROR = 2;
    public static final int DEFEATED = 3;

    private int stage = FRIENDLY;
    private int challengeTicks = 0;
    private int requestIndex = 0;
    private int defeatedTicks = 0;
    private boolean started = false;
    private final Random random = new Random();

    private static final Item[] REQUESTS = new Item[] {
        Item.getItemFromBlock(Blocks.log),
        Item.getItemFromBlock(Blocks.cobblestone),
        Items.coal,
        Items.iron_ingot
    };
    private static final int[] REQUEST_COUNTS = new int[] {8, 12, 8, 5};

    public EntityTheSuit(World world) {
        super(world);
        this.setSize(0.6F, 1.8F);
        this.experienceValue = 12;
        this.tasks.addTask(6, new EntityAIWander(this, 0.6D));
        this.tasks.addTask(7, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        this.tasks.addTask(8, new EntityAILookIdle(this));
        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(36.0D);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.25D);
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(5.0D);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(32.0D);
    }

    public int getStage() { return stage; }

    private void setStage(int value) {
        if (stage == value) return;
        stage = value;
        if (!worldObj.isRemote) {
            if (stage == WARNING) sayNearby("Ти ж не забув про моє прохання?..");
            if (stage == HORROR) {
                sayNearby("ЧОГО ТИ МЕНІ НЕ ДОПОМОГ?! ТЕПЕР Я ТЕБЕ ВБ'ЮЮЮЮЮ!");
                worldObj.playSoundAtEntity(this, "mob.enderdragon.growl", 1.0F, 0.65F);
                getNavigator().clearPathEntity();
                tasks.addTask(2, new EntityAIAttackOnCollide(this, EntityPlayer.class, 1.15D, false));
                targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
                getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.38D);
            }
        }
    }

    private void sayNearby(String message) {
        if (worldObj.isRemote) return;
        for (Object obj : worldObj.playerEntities) {
            EntityPlayer player = (EntityPlayer)obj;
            if (getDistanceToEntity(player) < 24.0F) {
                player.addChatMessage(new ChatComponentText("§c[THE SUIT] §f" + message));
            }
        }
    }

    @Override
    public boolean interact(EntityPlayer player) {
        if (worldObj.isRemote || stage >= HORROR) return true;
        if (!started) {
            started = true;
            challengeTicks = 0;
            sayNearby("Привіт! Допоможеш мені з кількома ресурсами?");
            showRequest(player);
            return true;
        }

        ItemStack held = player.getHeldItem();
        Item needed = REQUESTS[Math.min(requestIndex, REQUESTS.length - 1)];
        int count = REQUEST_COUNTS[Math.min(requestIndex, REQUEST_COUNTS.length - 1)];
        if (held != null && held.getItem() == needed && held.stackSize >= count) {
            if (!player.capabilities.isCreativeMode) held.stackSize -= count;
            if (held.stackSize <= 0) player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
            requestIndex++;
            challengeTicks = 0;
            worldObj.playSoundAtEntity(this, "random.orb", 0.8F, 1.2F);
            if (requestIndex >= REQUESTS.length) {
                sayNearby("Дякую! Ти справді мені допоміг.");
                setDead();
            } else {
                if (requestIndex >= 2) setStage(WARNING);
                sayNearby("Чудово. Але мені потрібно ще дещо...");
                showRequest(player);
            }
        } else {
            player.addChatMessage(new ChatComponentText("§e[THE SUIT] §fЦе не те, що мені потрібно."));
        }
        return true;
    }

    private void showRequest(EntityPlayer player) {
        int i = Math.min(requestIndex, REQUESTS.length - 1);
        String[] names = new String[] {"дерева", "бруківки", "вугілля", "залізних злитків"};
        player.addChatMessage(new ChatComponentText("§a[THE SUIT] §fПринеси мені " + REQUEST_COUNTS[i] + " од. " + names[i] + "."));
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (worldObj.isRemote) return;

        if (stage == DEFEATED) {
            defeatedTicks++;
            if (defeatedTicks > 100) setDead();
            return;
        }

        if (started && stage < HORROR) {
            challengeTicks++;
            if (challengeTicks > 1200 && stage == FRIENDLY) {
                setStage(WARNING);
            }
            if (challengeTicks > 3600) {
                setStage(HORROR);
            }
        }
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (stage == DEFEATED) return false;
        boolean result = super.attackEntityFrom(source, amount);
        if (!worldObj.isRemote && isEntityAlive() && getHealth() <= 1.0F && stage == HORROR) {
            setHealth(1.0F);
            stage = DEFEATED;
            tasks.taskEntries.clear();
            targetTasks.taskEntries.clear();
            getNavigator().clearPathEntity();
            sayNearby("Ти... ти мене переміг...");
            worldObj.playSoundAtEntity(this, "random.anvil_land", 0.8F, 0.7F);
            defeatedTicks = 0;
        }
        return result;
    }

    @Override
    protected void dropFewItems(boolean recentlyHit, int looting) {
        if (stage == HORROR || stage == DEFEATED) {
            entityDropItem(new ItemStack(Items.string, 1), 0.0F);
        }
    }

    @Override
    protected void fall(float distance) {
        super.fall(distance);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("SuitStage", stage);
        tag.setInteger("ChallengeTicks", challengeTicks);
        tag.setInteger("RequestIndex", requestIndex);
        tag.setInteger("DefeatedTicks", defeatedTicks);
        tag.setBoolean("ChallengeStarted", started);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        stage = tag.getInteger("SuitStage");
        challengeTicks = tag.getInteger("ChallengeTicks");
        requestIndex = tag.getInteger("RequestIndex");
        defeatedTicks = tag.getInteger("DefeatedTicks");
        started = tag.getBoolean("ChallengeStarted");
    }

    @Override
    public boolean getCanSpawnHere() {
        return super.getCanSpawnHere() && rand.nextInt(4) == 0;
    }
}
