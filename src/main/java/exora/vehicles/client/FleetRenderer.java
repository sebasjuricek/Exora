package exora.vehicles.client;

import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import exora.vehicles.*;
import static exora.vehicles.Fleet.Body.*;
import java.util.*;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

/** Body panels share a brushed surface. Parts are baked once, in sixteenths, nose toward +Z. */
public final class FleetRenderer<T extends Entity> extends EntityRenderer<T> {
    private static final ResourceLocation SURFACE = ResourceLocation.parse("exora:textures/entity/coachwork.png");
    private static final int PAINT = -1, TIRE = 0x242833, GLASS = 0x284556, RAIL = 0x454f57,
            RIM = 0xb8c7cb, LIGHT = 0xffefbf, STOP = 0xff5635;
    private record Piece(ModelPart part, int tint, int axle) {}
    private final Map<Fleet.Body,List<Piece>> cars = new EnumMap<>(Fleet.Body.class);
    private final List<Piece> bot = new ArrayList<>();

    public FleetRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        shadowRadius = 1;
        for (var type : Fleet.Body.values()) cars.put(type, coach(type));
        box(bot, RAIL, -4,0,-4,8,3,8);
        box(bot, 0xe9aa4f, -3,3,-3,6,2,6);
        box(bot, GLASS, -2,5,-1,4,2,3);
        box(bot, LIGHT, -1,5,2,2,1,1);
        for (int s : new int[]{-1,1}) {
            box(bot, TIRE, s*4-1,0,-4,2,3,8);
            box(bot, RIM, s*4-1,3,-3,2,1,6);
        }
    }

    private static void box(List<Piece> parts, int color, float x,float y,float z,float w,float h,float d) {
        part(parts, color, 0, x,y,z,w,h,d, 0,0,0,0);
    }

    private static void part(List<Piece> parts, int tint, int axle, float x,float y,float z,float w,float h,float d,
                             float cx,float cy,float cz,float tilt) {
        var mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("part", CubeListBuilder.create().texOffs(0,0).addBox(x,y,z,w,h,d),
                PartPose.offsetAndRotation(cx,cy,cz,tilt,0,0));
        parts.add(new Piece(LayerDefinition.create(mesh, 256,128).bakeRoot().getChild("part"), tint, axle));
    }

    private static List<Piece> coach(Fleet.Body body) {
        var list = new ArrayList<Piece>();
        boolean truck = body == RELAY, utility = body == FACET || truck;
        boolean guard = body == BASTION, low = body == KESTREL;
        int front = truck ? 16 : guard ? 11 : low ? 6 : 8;
        int back = utility ? 0 : low ? -8 : -12;
        int hi = truck ? 24 : low ? 16 : guard ? 20 : 19;
        int length = truck ? 22 : body == JUNIPER ? 16 : 19;
        int belt = low ? 10 : 12;
        box(list,TIRE,-10,3,-length,20,4,2*length);
        box(list,PAINT,-12,6,-length,24,belt-6,2*length);
        box(list,RAIL,-12,4,length-1,24,2,2);
        box(list,RAIL,-12,4,-length-1,24,2,2);
        box(list,TIRE,-6,7,length,12,3,1);
        box(list,RIM,-5,8,length+1,10,.5f,.25f);
        box(list,PAINT,-10,belt,back,20,1,front-back);
        box(list,PAINT,-10,hi,back,20,1,front-back);
        box(list,GLASS,-9,belt,back,18,hi-belt,1);
        box(list,RAIL,-10,belt,front-3,20,1,3);
        part(list,GLASS,0,-9,0,0,18,hi-belt,1,0,belt,front,truck ? -.09f : -.39f);
        if (utility) {
            box(list,RAIL,-11,belt,-length,22,1,length);
            box(list,PAINT,-12,belt,-length,24,3,1);
            for (int i=-8; i<=8; i+=4) box(list,TIRE,i,belt+1,-length+1,.6f,.4f,length-1);
        }
        if (guard) {
            box(list,RAIL,-9,hi+1,-9,18,2,15);
            box(list,PAINT,-6,hi+3,-7,12,3,10);
            box(list,GLASS,-4,hi+4,3,8,1,1);
            box(list,RAIL,-9,14,front,18,4,1);
        }
        if (low) box(list,RAIL,-12,13,-length,24,1,3);
        for (int side : new int[]{-1,1}) {
            int x = side*10;
            box(list,PAINT,x-1,belt,back,2,hi-belt,2);
            box(list,PAINT,x-1,belt,(back+front)/2,2,hi-belt,1);
            part(list,PAINT,0,-1,0,0,2,hi-belt,1,x,belt,front,truck ? -.09f : -.39f);
            box(list,RAIL,x-1,belt,back+2,2,1,front-back-2);
            box(list,RAIL,side*13-1,belt+1,front-2,2,2,2);
            box(list,RIM,side*12-.5f,belt-2,back+3,1,1,3);
            box(list,RAIL,side*5-3,belt,back+3,6,4,2);
            box(list,TIRE,side*5-2,belt+4,back+3,4,2,2);
            box(list,LIGHT,side*9-2,belt-3,length,4,2,1);
            box(list,STOP,side*9-2,belt-3,-length-1,4,2,1);
            if (utility) box(list,PAINT,side*11-1,belt,-length,2,3,length);
            if (low) box(list,TIRE,side*8-1,10,-length+1,2,3,1);
            if (guard) box(list,RAIL,side*12-1,6,-length+1,2,6,2*length-2);
            for (int axle : new int[]{-1,1}) {
                int z = axle*(length-5);
                box(list,RAIL,side*11-2,9,z-5,4,1,10);
                // Two crossing tire sections give the wheel eight flats. Hub index shows rolling speed.
                for (int i=0; i<2; i++) part(list,TIRE,axle,-2,-3.75f,-3.75f,4,7.5f,7.5f,
                        side*12,5,z,i*.7854f);
                part(list,RIM,axle,-.5f,-2.5f,-2.5f,1,5,5,side*14,5,z,0);
                part(list,RAIL,axle,-.5f,-1,-1,1,3,2,side*14.5f,5,z,0);
            }
        }
        return list;
    }

    @Override public ResourceLocation getTextureLocation(T entity) { return SURFACE; }

    @Override public void render(T entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-yaw));
        var buffer = buffers.getBuffer(RenderType.entitySolid(SURFACE));
        RoadVehicle car = entity instanceof RoadVehicle v ? v : null;
        var list = car == null ? bot : cars.get(car.body());
        int color = car == null ? RIM : car.color() >= 0 ? car.color() : switch (car.body()) {
            case JUNIPER -> 0x36a998;
            case KESTREL -> 0xed673e;
            case FACET -> 0x9ac4d3;
            case RELAY -> 0xeba636;
            case BASTION -> 0x728067;
        };
        for (Piece piece : list) {
            var part = piece.part;
            int tint = piece.tint == PAINT ? color : piece.tint;
            if (piece.axle != 0) {
                part.resetPose();
                part.xRot += (car.travel + partial*car.speed()) * 3.2f;
                if (piece.axle > 0) part.yRot = -.3f * car.steer();
            }
            if (car != null && car.damage() > 65 && piece.tint == PAINT) tint = (tint & 0xfefefe) >> 1;
            part.render(pose, buffer, tint == LIGHT || tint == STOP ? LightTexture.FULL_BRIGHT : light,
                    OverlayTexture.NO_OVERLAY, 0xff000000 | tint);
        }
        pose.popPose();
        super.render(entity,yaw,partial,pose,buffers,light);
    }
}
