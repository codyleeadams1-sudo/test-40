package com.penguinmod.client;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * All penguin animation in one place (plain, tamed and baby model use it): a goofy waddle with a
 * little hop, head bob and flapping flippers, idle flaps and tail wags, belly sliding / swimming and
 * sitting - all blended smoothly in and out. Every value is added on top of the part's start pose.
 */
final class PenguinAnimator {
    private static final float LIE_PITCH = 1.5708F;   // 90 degrees: belly down

    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart flipperPos;
    private final ModelPart flipperNeg;
    private final ModelPart tail;
    private final ModelPart footPos;
    private final ModelPart footNeg;
    private final float unit;       // size of the model compared to the plain penguin
    private final float lieRaise;   // lying: lift the body so the belly touches the ground
    private final float lieShift;   // lying: centre the body
    private final float footBack;   // lying: feet trail behind
    private final float sitDrop;    // sitting: sink onto the feet
    private final float sitFoot;    // sitting: feet move forward
    private final boolean canLie;

    PenguinAnimator(ModelPart body, ModelPart head, ModelPart flipperPos, ModelPart flipperNeg, ModelPart tail,
                    ModelPart footPos, ModelPart footNeg, float unit, float lieRaise, float lieShift,
                    float footBack, float sitDrop, float sitFoot, boolean canLie) {
        this.body = body;
        this.head = head;
        this.flipperPos = flipperPos;
        this.flipperNeg = flipperNeg;
        this.tail = tail;
        this.footPos = footPos;
        this.footNeg = footNeg;
        this.unit = unit;
        this.lieRaise = lieRaise;
        this.lieShift = lieShift;
        this.footBack = footBack;
        this.sitDrop = sitDrop;
        this.sitFoot = sitFoot;
        this.canLie = canLie;
    }

    void animate(PenguinRenderState s) {
        float t = s.ageInTicks;
        float walk = s.walkAnimationPos * 0.6662F;
        float amount = Mth.clamp(s.walkAnimationSpeed * 1.4F, 0.0F, 1.0F);
        float lie = this.canLie ? s.lieAmount : 0.0F;
        float swim = this.canLie ? s.swimAmount : 0.0F;
        float stand = 1.0F - lie;
        float sit = this.canLie ? s.sitAmount * stand : 0.0F;
        float idle = 1.0F - amount;
        float step = Math.abs(Mth.sin(walk));
        float paddle = Mth.cos(t * 0.55F);

        // ---- body: waddle, twist, lean and a little hop on every step
        this.body.zRot += Mth.cos(walk) * 0.2F * amount * stand
                + Mth.sin(t * 0.5F) * 0.05F * lie * (1.0F - swim);   // slide wobble
        this.body.yRot += Mth.sin(walk) * 0.08F * amount * stand;
        this.body.xRot += 0.12F * amount * stand;
        this.body.y -= step * this.unit * amount * stand;
        // lying (slide / swim)
        this.body.xRot += LIE_PITCH * lie;
        this.body.y += -this.lieRaise * lie + Mth.sin(t * 0.15F) * 0.6F * this.unit * lie * swim;
        this.body.z += this.lieShift * lie;
        // sitting (with a breathing bob)
        this.body.y += this.sitDrop * sit + Mth.sin(t * 0.1F) * 0.25F * this.unit * sit;
        this.body.xRot -= 0.12F * sit;

        // ---- head: looks around, bobs against the waddle, curious idle tilt
        this.head.yRot += s.yRot * Mth.DEG_TO_RAD;
        this.head.xRot += s.xRot * Mth.DEG_TO_RAD * (1.0F - 0.5F * lie)
                + lie * (-LIE_PITCH - 0.2F)
                + Mth.sin(walk * 2.0F) * 0.05F * amount * stand;
        this.head.zRot += -Mth.cos(walk) * 0.15F * amount * stand
                + Mth.sin(t * 0.07F) * 0.05F * idle * stand
                + Mth.sin(t * 0.04F) * 0.1F * sit;

        // ---- flippers: sway, flap when walking, excited flap bursts when standing still
        float excited = Math.max(0.0F, Mth.sin(t * 0.05F) - 0.85F) / 0.15F;
        float flap = Mth.cos(t * 0.09F) * 0.05F * stand
                + excited * (0.3F + Mth.cos(t * 0.9F) * 0.35F) * idle * stand
                + (0.3F + Mth.cos(walk * 2.0F) * 0.25F) * amount * stand
                + lie * (0.7F * (1.0F - swim) + (0.5F + paddle * 0.5F) * swim)
                + 0.15F * sit;
        this.flipperPos.zRot += flap;
        this.flipperNeg.zRot -= flap;
        float swing = Mth.cos(walk) * 0.4F * amount * stand;
        this.flipperPos.xRot += swing;
        this.flipperNeg.xRot -= swing;

        // ---- feet: alternate steps / kick when swimming / trail behind when lying
        this.footPos.xRot += Mth.cos(walk) * 0.9F * amount * stand + swim * paddle * 0.5F;
        this.footNeg.xRot += Mth.cos(walk + Mth.PI) * 0.9F * amount * stand - swim * paddle * 0.5F;
        float footZ = this.footBack * lie - this.sitFoot * sit;
        this.footPos.z += footZ;
        this.footNeg.z += footZ;

        // ---- tail: wag when walking, lazy idle wag, wiggle when sliding / swimming
        this.tail.yRot += Mth.cos(walk) * 0.3F * amount * stand
                + Mth.sin(t * 0.15F) * 0.1F * idle * stand
                + paddle * 0.3F * lie * swim
                + Mth.sin(t * 0.4F) * 0.15F * lie * (1.0F - swim);
        this.tail.xRot += Mth.sin(walk * 2.0F) * 0.15F * amount * stand;
    }
}
