package oas.dreyka.oascore.config.sync;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mojang.authlib.GameProfile;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import oas.dreyka.oascore.config.fixture.GameBoot;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import sun.misc.Unsafe;

/** Checks who may change a rule. */
public class EditPermissionTest {
    private static boolean operator;
    private static MinecraftServer server;
    private static ServerPlayer player;

    @BeforeAll
    static void standIns() throws ReflectiveOperationException {
        GameBoot.start();
        Field unsafeField = Unsafe.class.getDeclaredField("theUnsafe");
        unsafeField.setAccessible(true);
        Unsafe unsafe = (Unsafe) unsafeField.get(null);
        server = (MinecraftServer) unsafe.allocateInstance(DedicatedServer.class);
        player = (ServerPlayer) unsafe.allocateInstance(playerWithChosenRights());
        Field profile = Arrays.stream(Player.class.getDeclaredFields())
            .filter(field -> field.getType() == GameProfile.class).findFirst().orElseThrow();
        profile.setAccessible(true);
        profile.set(player, new GameProfile(UUID.randomUUID(), "someone"));
    }

    @Test
    void aPlayerWhoIsNotAnOperatorMayNotChangeARule() {
        operator = false;
        assertFalse(EditPermission.canEdit(server, player));
    }

    @Test
    void anOperatorMayChangeARule() {
        operator = true;
        assertTrue(EditPermission.canEdit(server, player));
    }

    public static Object rights(Class<?> type) throws ReflectiveOperationException {
        if (type == boolean.class) {
            return operator;
        }
        return type.getField(operator ? "ALL_PERMISSIONS" : "NO_PERMISSIONS").get(null);
    }

    private static Class<?> playerWithChosenRights() throws IllegalAccessException {
        String parent = Type.getInternalName(ServerPlayer.class);
        ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        writer.visit(Opcodes.V17, Opcodes.ACC_PUBLIC, Type.getInternalName(EditPermissionTest.class) + "Player",
            null, parent, null);
        for (Method method : ServerPlayer.class.getMethods()) {
            if (method.getName().equals("permissions") || method.getName().equals("hasPermissions")) {
                answerWithChosenRights(writer, method);
            }
        }
        writer.visitEnd();
        return MethodHandles.lookup().defineClass(writer.toByteArray());
    }

    private static void answerWithChosenRights(ClassWriter writer, Method method) {
        Class<?> type = method.getReturnType();
        MethodVisitor code = writer.visitMethod(Opcodes.ACC_PUBLIC, method.getName(),
            Type.getMethodDescriptor(method), null, null);
        code.visitCode();
        if (type == boolean.class) {
            code.visitFieldInsn(Opcodes.GETSTATIC, "java/lang/Boolean", "TYPE", "Ljava/lang/Class;");
        } else {
            code.visitLdcInsn(Type.getType(type));
        }
        code.visitMethodInsn(Opcodes.INVOKESTATIC, Type.getInternalName(EditPermissionTest.class), "rights",
            "(Ljava/lang/Class;)Ljava/lang/Object;", false);
        if (type == boolean.class) {
            code.visitTypeInsn(Opcodes.CHECKCAST, "java/lang/Boolean");
            code.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "java/lang/Boolean", "booleanValue", "()Z", false);
            code.visitInsn(Opcodes.IRETURN);
        } else {
            code.visitTypeInsn(Opcodes.CHECKCAST, Type.getInternalName(type));
            code.visitInsn(Opcodes.ARETURN);
        }
        code.visitMaxs(0, 0);
        code.visitEnd();
    }
}
