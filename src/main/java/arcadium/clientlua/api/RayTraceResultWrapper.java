package arcadium.clientlua.api;

import net.minecraft.util.MovingObjectPosition;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.lib.OneArgFunction;

public class RayTraceResultWrapper {

    public static LuaValue wrap(MovingObjectPosition mop) {
        if (mop == null) return LuaValue.NIL;

        LuaTable table = new LuaTable();
        table.set("type", LuaValue.valueOf(mop.typeOfHit.name()));
        table.set("isMiss", LuaValue.valueOf(mop.typeOfHit == MovingObjectPosition.MovingObjectType.MISS));
        table.set("isBlock", LuaValue.valueOf(mop.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK));
        table.set("isEntity", LuaValue.valueOf(mop.typeOfHit == MovingObjectPosition.MovingObjectType.ENTITY));

        if (mop.hitVec != null) {
            table.set("hitX", LuaValue.valueOf(mop.hitVec.xCoord));
            table.set("hitY", LuaValue.valueOf(mop.hitVec.yCoord));
            table.set("hitZ", LuaValue.valueOf(mop.hitVec.zCoord));
        }

        if (mop.getBlockPos() != null) {
            table.set("blockX", LuaValue.valueOf(mop.getBlockPos().getX()));
            table.set("blockY", LuaValue.valueOf(mop.getBlockPos().getY()));
            table.set("blockZ", LuaValue.valueOf(mop.getBlockPos().getZ()));
        }

        if (mop.entityHit != null) {
            table.set("entity", EntityWrapper.wrap(mop.entityHit));
        } else {
            table.set("entity", LuaValue.NIL);
        }

        return table;
    }
}
