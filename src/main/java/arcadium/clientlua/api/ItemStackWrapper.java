package arcadium.clientlua.api;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.lib.OneArgFunction;

public class ItemStackWrapper {

    public static LuaValue wrap(ItemStack stack) {
        if (stack == null || stack.getItem() == null) return LuaValue.NIL;

        LuaTable table = new LuaTable();

        table.set("getName", new OneArgFunction() {
            @Override
            public LuaValue call(LuaValue self) {
                return LuaValue.valueOf(stack.getDisplayName());
            }
        });

        table.set("getUnlocalizedName", new OneArgFunction() {
            @Override
            public LuaValue call(LuaValue self) {
                return LuaValue.valueOf(stack.getUnlocalizedName());
            }
        });

        table.set("getId", new OneArgFunction() {
            @Override
            public LuaValue call(LuaValue self) {
                return LuaValue.valueOf(Item.getIdFromItem(stack.getItem()));
            }
        });

        table.set("getStackSize", new OneArgFunction() {
            @Override
            public LuaValue call(LuaValue self) {
                return LuaValue.valueOf(stack.stackSize);
            }
        });

        table.set("getMaxStackSize", new OneArgFunction() {
            @Override
            public LuaValue call(LuaValue self) {
                return LuaValue.valueOf(stack.getMaxStackSize());
            }
        });

        table.set("getDamage", new OneArgFunction() {
            @Override
            public LuaValue call(LuaValue self) {
                return LuaValue.valueOf(stack.getItemDamage());
            }
        });

        table.set("getMaxDamage", new OneArgFunction() {
            @Override
            public LuaValue call(LuaValue self) {
                return LuaValue.valueOf(stack.getMaxDamage());
            }
        });

        table.set("isEnchanted", new OneArgFunction() {
            @Override
            public LuaValue call(LuaValue self) {
                return LuaValue.valueOf(stack.isItemEnchanted());
            }
        });

        return table;
    }
}
