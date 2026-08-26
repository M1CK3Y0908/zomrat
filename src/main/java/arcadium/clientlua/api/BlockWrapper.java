package arcadium.clientlua.api;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockPos;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.lib.OneArgFunction;

public class BlockWrapper {

    public static LuaValue wrap(Block block, BlockPos pos, IBlockState state) {
        if (block == null) return LuaValue.NIL;

        LuaTable table = new LuaTable();

        table.set("getName", new OneArgFunction() {
            @Override
            public LuaValue call(LuaValue self) {
                return LuaValue.valueOf(block.getLocalizedName());
            }
        });

        table.set("getUnlocalizedName", new OneArgFunction() {
            @Override
            public LuaValue call(LuaValue self) {
                return LuaValue.valueOf(block.getUnlocalizedName());
            }
        });

        table.set("getId", new OneArgFunction() {
            @Override
            public LuaValue call(LuaValue self) {
                return LuaValue.valueOf(Block.getIdFromBlock(block));
            }
        });

        table.set("isAir", new OneArgFunction() {
            @Override
            public LuaValue call(LuaValue self) {
                return LuaValue.valueOf(block.getMaterial().isReplaceable() || Block.getIdFromBlock(block) == 0);
            }
        });

        table.set("isSolid", new OneArgFunction() {
            @Override
            public LuaValue call(LuaValue self) {
                return LuaValue.valueOf(block.getMaterial().isSolid());
            }
        });

        table.set("isLiquid", new OneArgFunction() {
            @Override
            public LuaValue call(LuaValue self) {
                return LuaValue.valueOf(block.getMaterial().isLiquid());
            }
        });

        if (pos != null) {
            table.set("getX", new OneArgFunction() {
                @Override
                public LuaValue call(LuaValue self) {
                    return LuaValue.valueOf(pos.getX());
                }
            });
            table.set("getY", new OneArgFunction() {
                @Override
                public LuaValue call(LuaValue self) {
                    return LuaValue.valueOf(pos.getY());
                }
            });
            table.set("getZ", new OneArgFunction() {
                @Override
                public LuaValue call(LuaValue self) {
                    return LuaValue.valueOf(pos.getZ());
                }
            });
        }

        return table;
    }
}
