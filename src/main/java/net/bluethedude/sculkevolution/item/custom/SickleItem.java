package net.bluethedude.sculkevolution.item.custom;

import net.bluethedude.sculkevolution.SculkEvolutionConfig;
import net.bluethedude.sculkevolution.entity.damage.SculkDamageTypeTags;
import net.bluethedude.sculkevolution.enchantment.SculkEnchantments;
import net.bluethedude.sculkevolution.sound.SculkSoundEvents;
import net.bluethedude.sculkevolution.util.SculkDataComponents;
import net.minecraft.advancement.criterion.Criteria;
import net.minecraft.block.Blocks;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.type.ToolComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.stat.Stats;
import net.minecraft.text.Text;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.*;

public class SickleItem extends SwordItem implements PreHitItem {

    private boolean sculkLunging;
    private int sculkLungeTicks;
    private float attackCooldownProgress;

    public SickleItem(ToolMaterial material, Settings settings) {
        super(material, settings.component(DataComponentTypes.TOOL, material.createComponent(BlockTags.HOE_MINEABLE)));
    }


    public int getSculkCharge(ItemStack stack) {
        if (stack.contains(SculkDataComponents.SCULK_CHARGE)) {
            return Objects.requireNonNull(stack.get(SculkDataComponents.SCULK_CHARGE));
        } else {
            return 0;
        }
    }

    public void setSculkCharge(ItemStack stack, int sculkCharge) {
        stack.set(SculkDataComponents.SCULK_CHARGE, sculkCharge);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        if (SculkEvolutionConfig.sickleTooltipVisible && getSculkCharge(stack) > 0) {
            tooltip.addLast(Text.translatable("tooltip.sculkevolution.sickle.sculk_damage",
                    AttributeModifiersComponent.DECIMAL_FORMAT.format(getSculkCharge(stack) * SculkEvolutionConfig.sickleDamageMultiplier))
                    .formatted(Formatting.AQUA)
            );
            if (stack.hasEnchantments()) {
                tooltip.addLast(Text.empty());
            }
        }

        super.appendTooltip(stack, context, tooltip, type);
    }

    public boolean isChargeBarVisible(ItemStack stack) {
        return SculkEvolutionConfig.sickleBarVisible && getSculkCharge(stack) > 0;
    }

    public int getChargeBarStep(ItemStack stack) {
        return MathHelper.clamp(Math.round(getSculkCharge(stack) * 13.0F / (SculkEvolutionConfig.sickleSculkGrowth * 3)), 0, 13);
    }

    public int getChargeBarColor() {
        return 5636095;
    }

    public static AttributeModifiersComponent createAttributeModifiers(ToolMaterial material, float baseAttackDamage, float attackSpeed) {
        return AttributeModifiersComponent.builder()
                .add(
                        EntityAttributes.GENERIC_ATTACK_DAMAGE,
                        new EntityAttributeModifier(BASE_ATTACK_DAMAGE_MODIFIER_ID, baseAttackDamage + material.getAttackDamage(), EntityAttributeModifier.Operation.ADD_VALUE),
                        AttributeModifierSlot.MAINHAND
                )
                .add(
                        EntityAttributes.GENERIC_ATTACK_SPEED,
                        new EntityAttributeModifier(BASE_ATTACK_SPEED_MODIFIER_ID, attackSpeed, EntityAttributeModifier.Operation.ADD_VALUE),
                        AttributeModifierSlot.MAINHAND
                )
                .build();
    }

    public static ToolComponent createToolComponent() {
        return new ToolComponent(List.of(
                ToolComponent.Rule.ofAlwaysDropping(List.of(Blocks.COBWEB), 15.0F),
                ToolComponent.Rule.of(BlockTags.SWORD_EFFICIENT, 5.0F)
        ), 1.0F, 1);
    }

    @Override
    public int getEnchantability() {
        return 15;
    }

    public static boolean hasEnchantment(ItemStack stack, RegistryKey<Enchantment> enchantment) {
        return stack.getEnchantments().getEnchantments().toString().
                contains(enchantment.getValue().toString());
    }

    @Override
    public int getMaxUseTime(ItemStack stack, LivingEntity user) {
        if (hasEnchantment(stack, SculkEnchantments.ECHO_CHAMBER)) {
            return 35;
        } else {
            return 0;
        }
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        //Echo Chamber Enchant Charge
        if (hasEnchantment(stack, SculkEnchantments.ECHO_CHAMBER)) {
            if (getSculkCharge(stack) >= SculkEvolutionConfig.sickleSculkGrowth) {
                world.playSound(
                        null,
                        user.getX(),
                        user.getY(),
                        user.getZ(),
                        SculkSoundEvents.ITEM_SICKLE_SONIC_CHARGE,
                        SoundCategory.PLAYERS,
                        3.0F,
                        1.0F
                );
                user.setCurrentHand(hand);
                return TypedActionResult.consume(stack);
            }
        }
        //Hemostasis Enchant Use
        if (hasEnchantment(stack, SculkEnchantments.HEMOSTASIS)) {
            if (getSculkCharge(stack) >= SculkEvolutionConfig.sickleSculkGrowth && user.getHealth() < user.getMaxHealth()) {
                world.playSound(
                        null,
                        user.getX(),
                        user.getY(),
                        user.getZ(),
                        SculkSoundEvents.ITEM_SICKLE_HEAL_USER,
                        SoundCategory.PLAYERS,
                        3.0F,
                        1.0F
                );
                if (!world.isClient) {
                    ((ServerWorld) world).spawnParticles(
                            ParticleTypes.SCULK_CHARGE_POP,
                            user.getX(),
                            (user.getY() + user.getEyeY()) / 2,
                            user.getZ(),
                            10, 0.3, 0.3, 0.3, 0
                    );
                }
                user.heal(4.0F);
                user.getItemCooldownManager().set(this, SculkEvolutionConfig.hemostasisCooldown);
                stack.damage(1, user, EquipmentSlot.MAINHAND);
                setSculkCharge(stack, getSculkCharge(stack) - SculkEvolutionConfig.sickleSculkGrowth);
                return TypedActionResult.success(stack);
            }
        }
        //Hemostasis Enchant Use
        if (hasEnchantment(stack, SculkEnchantments.SOUL_LUNGE)) {
            if (getSculkCharge(stack) >= SculkEvolutionConfig.sickleSculkGrowth && !user.isFallFlying()) {
                Vec3d userRotation = user.getRotationVector();
                Vec3d userVelocity = user.getVelocity();
                user.setVelocity(
                        userVelocity.add(
                                userRotation.x * 0.1 + (userRotation.x * SculkEvolutionConfig.soulLungeVelocity - userVelocity.x) * 0.5,
                                userRotation.y * 0.1 + (userRotation.y * SculkEvolutionConfig.soulLungeVelocity - userVelocity.y) * 0.5,
                                userRotation.z * 0.1 + (userRotation.z * SculkEvolutionConfig.soulLungeVelocity - userVelocity.z) * 0.5
                        )
                );
                world.playSound(
                        null,
                        user.getX(),
                        user.getY(),
                        user.getZ(),
                        SculkSoundEvents.ITEM_SICKLE_SONIC_BOOM,
                        SoundCategory.PLAYERS,
                        3.0F,
                        3.0F
                );

                sculkLunging = true;
                user.getItemCooldownManager().set(this, SculkEvolutionConfig.soulLungeCooldown);
                stack.damage(1, user, EquipmentSlot.MAINHAND);
                setSculkCharge(stack, getSculkCharge(stack) - SculkEvolutionConfig.sickleSculkGrowth);
                return TypedActionResult.success(stack);
            }
        }
        return TypedActionResult.fail(stack);
    }

    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        //Echo Chamber Enchant Use
        if (hasEnchantment(stack, SculkEnchantments.ECHO_CHAMBER)) {
            if (user instanceof PlayerEntity player && getSculkCharge(stack) >= SculkEvolutionConfig.sickleSculkGrowth) {
                if(!world.isClient) {
                    spawnSonicBoom(stack, world, user);
                }
                if (hasEnchantment(stack, SculkEnchantments.REPULSE)) {
                    if (getSculkCharge(stack) >= SculkEvolutionConfig.sickleSculkGrowth * 3) {
                        player.getItemCooldownManager().set(this, SculkEvolutionConfig.echoChamberRepulseCooldown * 2);
                        stack.damage(10, player, EquipmentSlot.MAINHAND);
                    } else if (getSculkCharge(stack) >= SculkEvolutionConfig.sickleSculkGrowth * 2) {
                        player.getItemCooldownManager().set(this, (int) (SculkEvolutionConfig.echoChamberRepulseCooldown * 1.5));
                        stack.damage(5, player, EquipmentSlot.MAINHAND);
                    } else {
                        player.getItemCooldownManager().set(this, SculkEvolutionConfig.echoChamberRepulseCooldown);
                        stack.damage(1, player, EquipmentSlot.MAINHAND);
                    }
                    setSculkCharge(stack, getSculkCharge(stack) - SculkEvolutionConfig.sickleSculkGrowth);
                } else {
                    if (getSculkCharge(stack) >= SculkEvolutionConfig.sickleSculkGrowth * 3) {
                        player.getItemCooldownManager().set(this, SculkEvolutionConfig.echoChamberCooldown * 2);
                        stack.damage(10, player, EquipmentSlot.MAINHAND);
                    } else if (getSculkCharge(stack) >= SculkEvolutionConfig.sickleSculkGrowth * 2) {
                        player.getItemCooldownManager().set(this, (int) (SculkEvolutionConfig.echoChamberCooldown * 1.5));
                        stack.damage(5, player, EquipmentSlot.MAINHAND);
                    } else {
                        player.getItemCooldownManager().set(this, SculkEvolutionConfig.echoChamberCooldown);
                        stack.damage(1, player, EquipmentSlot.MAINHAND);
                    }
                    setSculkCharge(stack, 0);
                }
                player.incrementStat(Stats.USED.getOrCreateStat(this));
            }
            return stack;
        } else {
            return null;
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        if(entity instanceof LivingEntity livingEntity) {
            //Soul Lunge Particles
            if(sculkLunging) {
                if (world instanceof ServerWorld server) {
                    server.spawnParticles(
                            ParticleTypes.SCULK_SOUL,
                            livingEntity.getX(),
                            (livingEntity.getY() + livingEntity.getEyeY()) / 2,
                            livingEntity.getZ(),
                            1, 0.3, 0.3, 0.3, 0
                    );
                    server.spawnParticles(
                            ParticleTypes.SOUL_FIRE_FLAME,
                            livingEntity.getX(),
                            (livingEntity.getY() + livingEntity.getEyeY()) / 2,
                            livingEntity.getZ(),
                            2, 0.3, 0.3, 0.3, 0
                    );
                    sculkLungeTicks++;
                    if (sculkLungeTicks % 15 == 0 || livingEntity.hurtTime != 0 || livingEntity.getVelocity() == Vec3d.ZERO) {
                        sculkLunging = false;
                    }
                }
            }
            //Sickle Resetting Logic
            if(selected || slot == 99) {
                if (livingEntity.hurtTime >= 9 && getSculkCharge(stack) != 0) {
                    DamageSource damageSource = livingEntity.getRecentDamageSource();
                    if (damageSource != null && !damageSource.isIn(SculkDamageTypeTags.WONT_RESET_SICKLE)) {
                        if (shouldResetDamage(livingEntity)) {
                            world.playSound(
                                    null,
                                    livingEntity.getX(),
                                    livingEntity.getY(),
                                    livingEntity.getZ(),
                                    SculkSoundEvents.ITEM_SICKLE_RESET,
                                    SoundCategory.PLAYERS,
                                    1.5F,
                                    1.25F / (world.getRandom().nextFloat() * 0.4F + 0.8F)
                            );
                            if (getSculkCharge(stack) >= SculkEvolutionConfig.sickleSculkGrowth && hasEnchantment(stack, SculkEnchantments.REPULSE)) {
                                if (livingEntity instanceof PlayerEntity playerEntity) {
                                    playerEntity.getItemCooldownManager().set(this, SculkEvolutionConfig.repulseCooldown);
                                }
                                setSculkCharge(stack, getSculkCharge(stack) - SculkEvolutionConfig.sickleSculkGrowth);
                            } else {
                                setSculkCharge(stack, 0);
                            }
                        }
                    }
                }
            }
            if (getSculkCharge(stack) > SculkEvolutionConfig.sickleSculkGrowth * 3) {
                setSculkCharge(stack, SculkEvolutionConfig.sickleSculkGrowth * 3);
            }
        }
    }

    @Override
    public void sculk_evolution$preHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker instanceof PlayerEntity user) {
            this.attackCooldownProgress = user.getAttackCooldownProgress(0.5F);
        }
    }

    @Override
    public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        World world = attacker.getWorld();
        if (shouldDealBonusDamage(attacker) && getSculkCharge(stack) < SculkEvolutionConfig.sickleSculkGrowth * 3) {
            if (!world.isClient) {
                setSculkCharge(stack, getSculkCharge(stack) + 1);
            }
            if (getSculkCharge(stack) == SculkEvolutionConfig.sickleSculkGrowth
                    || getSculkCharge(stack) == SculkEvolutionConfig.sickleSculkGrowth * 2
                    || getSculkCharge(stack) == SculkEvolutionConfig.sickleSculkGrowth * 3) {
                world.playSound(
                        null,
                        attacker.getX(),
                        attacker.getY(),
                        attacker.getZ(),
                        SculkSoundEvents.ITEM_SICKLE_GROW_LARGE,
                        SoundCategory.PLAYERS,
                        1.0F,
                        1.25F / (world.getRandom().nextFloat() * 0.4F + 0.8F)
                );
            } else {
                world.playSound(
                        null,
                        attacker.getX(),
                        attacker.getY(),
                        attacker.getZ(),
                        SculkSoundEvents.ITEM_SICKLE_GROW_SMALL,
                        SoundCategory.PLAYERS,
                        5.0F,
                        1.25F / (world.getRandom().nextFloat() * 0.4F + 0.8F)
                );
            }
        }
        if (getSculkCharge(stack) == SculkEvolutionConfig.sickleSculkGrowth * 3) {
            Criteria.USING_ITEM.trigger((ServerPlayerEntity) attacker, stack);
        }
        stack.damage(1, attacker, EquipmentSlot.MAINHAND);
        return super.postHit(stack, target, attacker);
    }

    @Override
    public float getBonusAttackDamage(Entity target, float baseAttackDamage, DamageSource damageSource) {
        if (damageSource.getSource() instanceof LivingEntity user) {
            ItemStack stack = user.getMainHandStack();
            if (stack.isOf(this)) {
                if (shouldDealBonusDamage(user)) {
                    return (float) getSculkCharge(stack) * SculkEvolutionConfig.sickleDamageMultiplier;
                } else {
                    return (getSculkCharge(stack) * SculkEvolutionConfig.sickleDamageMultiplier) / 4.0F;
                }
            } else {
                return 0.0F;
            }
        } else {
            return 0.0F;
        }
    }

    public boolean shouldResetDamage(LivingEntity attacker) {
        if (attacker instanceof PlayerEntity player) {
            return !player.getItemCooldownManager().isCoolingDown(this);
        } else {
            return true;
        }
    }

    public boolean shouldDealBonusDamage(LivingEntity attacker) {
        if (attacker instanceof PlayerEntity player) {
            return !player.getItemCooldownManager().isCoolingDown(this) && this.attackCooldownProgress >= 0.9F;
        } else {
            return true;
        }
    }

    private void spawnSonicBoom(ItemStack stack, World world, LivingEntity user) {
        world.playSound(null, user.getX(), user.getY(), user.getZ(), SculkSoundEvents.ITEM_SICKLE_SONIC_BOOM, SoundCategory.PLAYERS, 3.0f, 1.0f);

        float heightOffset = user.getStandingEyeHeight();
        int distance = 8;
        if (getSculkCharge(stack) >= SculkEvolutionConfig.sickleSculkGrowth * 3) {
            distance = 12;
        } else if (getSculkCharge(stack) >= SculkEvolutionConfig.sickleSculkGrowth * 2) {
            distance = 10;
        }

        Vec3d source = user.getPos().add(0.0, heightOffset, 0.0);
        Vec3d target = source.add(user.getRotationVector().multiply(distance));
        Vec3d offset = target.subtract(source);
        Vec3d normalized = offset.normalize();

        Set<Entity> hit = new HashSet<>();
        for (int particleIndex = 1; particleIndex < MathHelper.floor(offset.length()); ++particleIndex) {
            Vec3d particlePos = source.add(normalized.multiply(particleIndex));
            ((ServerWorld) world).spawnParticles(ParticleTypes.SONIC_BOOM, particlePos.x, particlePos.y, particlePos.z, 1, 0.0, 0.0, 0.0, 0.0);

            hit.addAll(world.getEntitiesByClass(LivingEntity.class, new Box(new BlockPos(
                    (int) particlePos.getX(), (int) particlePos.getY(), (int) particlePos.getZ())).expand(1),
                    it -> !(it instanceof TameableEntity tamed && tamed.isOwner(user)))
            );
        }

        hit.remove(user);

        for (Entity hitTarget : hit) {
            if(hitTarget instanceof LivingEntity mob) {
                mob.damage(world.getDamageSources().sonicBoom(user), 1.0f + getSculkCharge(stack));
                double vertical = (0.5 - mob.getAttributeValue(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE));
                double horizontal = 2.5 * (1.0 - mob.getAttributeValue(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE));
                mob.addVelocity(normalized.getX() * horizontal, normalized.getY() * vertical, normalized.getZ() * horizontal);
            }
        }
    }

    @Override
    public UseAction getUseAction (ItemStack stack) {
        return UseAction.SPEAR;
    }

    @Override
    public boolean canRepair(ItemStack stack, ItemStack ingredient) {
        return ingredient.isOf(Items.ECHO_SHARD);
    }
}
