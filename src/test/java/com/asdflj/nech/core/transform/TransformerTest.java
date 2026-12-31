package com.asdflj.nech.core.transform;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Handle;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InvokeDynamicInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

import com.asdflj.nech.NechConfig;
import com.asdflj.nech.core.NechClassTransformer;
import com.asdflj.nech.core.NechCorePlugin;
import com.asdflj.nech.core.transform.transformers.TransformerLateContains;
import com.asdflj.nech.core.transform.transformers.TransformerRegExp;
import com.asdflj.nech.core.transform.transformers.TransformerString;

public class TransformerTest {

    private static final String SHADER_SEARCH_ENGINE_NAME = "net.coderbot.iris.shaderpack.option.menu.ShaderSearchEngine";
    private static final String SHADER_SEARCH_ENGINE_INTERNAL = "net/coderbot/iris/shaderpack/option/menu/ShaderSearchEngine";
    private static final Handle STRING_CONCAT_WITH_CONSTANTS = new Handle(
        Opcodes.H_INVOKESTATIC,
        "java/lang/invoke/StringConcatFactory",
        "makeConcatWithConstants",
        "(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite;");
    private static final Handle STRING_CONCAT = new Handle(
        Opcodes.H_INVOKESTATIC,
        "java/lang/invoke/StringConcatFactory",
        "makeConcat",
        "(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite;");
    private static final Handle LAMBDA_METAFACTORY = new Handle(
        Opcodes.H_INVOKESTATIC,
        "java/lang/invoke/LambdaMetafactory",
        "metafactory",
        "(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite;");
    private static final Handle LAMBDA_ALT_METAFACTORY = new Handle(
        Opcodes.H_INVOKESTATIC,
        "java/lang/invoke/LambdaMetafactory",
        "altMetafactory",
        "(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite;");

    private boolean prevInitialized;
    private String[] prevLateAdditional;

    @Before
    public void setUp() {
        prevInitialized = NechCorePlugin.INITIALIZED;
        prevLateAdditional = NechConfig.transformerLateContainsAdditionalList;
    }

    @After
    public void tearDown() {
        NechCorePlugin.INITIALIZED = prevInitialized;
        NechConfig.transformerLateContainsAdditionalList = prevLateAdditional;
    }

    @Test
    public void testShaderSearchEngineWithStringConcatInvokeDynamic() {
        byte[] input = buildSyntheticShaderSearchEngine();
        NechCorePlugin.INITIALIZED = true;

        NechClassTransformer transformer = new NechClassTransformer();
        byte[] output = transformer.transform(SHADER_SEARCH_ENGINE_NAME, SHADER_SEARCH_ENGINE_NAME, input);

        ClassNode classNode = readClass(output);
        MethodNode method = findMethod(classNode, "computeMatchTier");
        assertNotNull(method);

        List<InvokeDynamicInsnNode> indys = findInvokeDynamics(method);
        assertEquals(1, indys.size());
        InvokeDynamicInsnNode concat = indys.get(0);
        assertEquals(STRING_CONCAT_WITH_CONSTANTS, concat.bsm);
        assertArrayEquals(new Object[] { "option.\u0001.comment" }, concat.bsmArgs);

        List<MethodInsnNode> matchContains = findMethodCalls(
            method,
            Opcodes.INVOKESTATIC,
            "com/asdflj/nech/utils/Match",
            "contains",
            "(Ljava/lang/String;Ljava/lang/CharSequence;)Z");
        assertEquals(1, matchContains.size());

        List<MethodInsnNode> stringContains = findMethodCalls(
            method,
            Opcodes.INVOKEVIRTUAL,
            "java/lang/String",
            "contains",
            "(Ljava/lang/CharSequence;)Z");
        assertTrue(stringContains.isEmpty());
    }

    @Test
    public void testInvokeDynamicWithZeroBsmArgs() {
        MethodNode method = new MethodNode(
            Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC,
            "concatAndContains",
            "(Ljava/lang/String;Ljava/lang/String;)Z",
            null,
            null);
        method.visitVarInsn(Opcodes.ALOAD, 0);
        method.visitVarInsn(Opcodes.ALOAD, 1);
        method.visitInvokeDynamicInsn(
            "makeConcat",
            "(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;",
            STRING_CONCAT);
        method.visitVarInsn(Opcodes.ALOAD, 1);
        method.visitMethodInsn(
            Opcodes.INVOKEVIRTUAL,
            "java/lang/String",
            "contains",
            "(Ljava/lang/CharSequence;)Z",
            false);
        method.visitInsn(Opcodes.IRETURN);

        boolean transformed = Transformer.transformInvoke(
            method,
            "java/lang/String",
            "contains",
            "com/asdflj/nech/utils/Match",
            "contains",
            "(Ljava/lang/String;Ljava/lang/CharSequence;)Z",
            false,
            Opcodes.INVOKESTATIC,
            "(Ljava/lang/Object;)Z",
            "(Ljava/lang/String;)Z");

        assertTrue(transformed);
        List<InvokeDynamicInsnNode> indys = findInvokeDynamics(method);
        assertEquals(1, indys.size());
        assertEquals(0, indys.get(0).bsmArgs.length);
        assertEquals(
            1,
            findMethodCalls(
                method,
                Opcodes.INVOKESTATIC,
                "com/asdflj/nech/utils/Match",
                "contains",
                "(Ljava/lang/String;Ljava/lang/CharSequence;)Z").size());
    }

    @Test
    public void testLambdaMetafactoryMethodReferenceStillTransformed() {
        MethodNode method = new MethodNode(
            Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC,
            "predicate",
            "(Ljava/lang/String;)Ljava/util/function/Predicate;",
            null,
            null);
        Handle stringContainsHandle = new Handle(
            Opcodes.H_INVOKEVIRTUAL,
            "java/lang/String",
            "contains",
            "(Ljava/lang/CharSequence;)Z");
        method.visitVarInsn(Opcodes.ALOAD, 0);
        method.visitInvokeDynamicInsn(
            "test",
            "(Ljava/lang/String;)Ljava/util/function/Predicate;",
            LAMBDA_METAFACTORY,
            Type.getType("(Ljava/lang/Object;)Z"),
            stringContainsHandle,
            Type.getType("(Ljava/lang/String;)Z"));
        method.visitInsn(Opcodes.ARETURN);

        boolean transformed = Transformer.transformInvoke(
            method,
            "java/lang/String",
            "contains",
            "com/asdflj/nech/utils/Match",
            "contains",
            "(Ljava/lang/String;Ljava/lang/CharSequence;)Z",
            false,
            Opcodes.INVOKESTATIC,
            "(Ljava/lang/Object;)Z",
            "(Ljava/lang/String;)Z");

        assertTrue(transformed);
        List<InvokeDynamicInsnNode> indys = findInvokeDynamics(method);
        assertEquals(1, indys.size());
        Object[] args = indys.get(0).bsmArgs;
        assertEquals(3, args.length);
        assertEquals(Type.getType("(Ljava/lang/Object;)Z"), args[0]);
        assertEquals(
            new Handle(
                Opcodes.H_INVOKESTATIC,
                "com/asdflj/nech/utils/Match",
                "contains",
                "(Ljava/lang/String;Ljava/lang/CharSequence;)Z"),
            args[1]);
        assertEquals(Type.getType("(Ljava/lang/String;)Z"), args[2]);
    }

    @Test
    public void testAltMetafactoryAndNonLambdaBootstrapNotCorrupted() {
        MethodNode method = new MethodNode(
            Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC,
            "otherIndys",
            "(Ljava/lang/String;)Ljava/lang/Object;",
            null,
            null);
        Handle stringContainsHandle = new Handle(
            Opcodes.H_INVOKEVIRTUAL,
            "java/lang/String",
            "contains",
            "(Ljava/lang/CharSequence;)Z");
        Handle customBsm = new Handle(
            Opcodes.H_INVOKESTATIC,
            "com/example/CustomBootstrap",
            "bootstrap",
            "(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/invoke/CallSite;");

        method.visitVarInsn(Opcodes.ALOAD, 0);
        method.visitInvokeDynamicInsn(
            "test",
            "(Ljava/lang/String;)Ljava/util/function/Predicate;",
            LAMBDA_ALT_METAFACTORY,
            Type.getType("(Ljava/lang/Object;)Z"),
            stringContainsHandle,
            Type.getType("(Ljava/lang/String;)Z"),
            Integer.valueOf(1));
        method.visitInsn(Opcodes.POP);

        method
            .visitInvokeDynamicInsn("custom", "()Ljava/lang/Object;", customBsm, "arg0", stringContainsHandle, "arg2");
        method.visitInsn(Opcodes.ARETURN);

        boolean transformed = Transformer.transformInvoke(
            method,
            "java/lang/String",
            "contains",
            "com/asdflj/nech/utils/Match",
            "contains",
            "(Ljava/lang/String;Ljava/lang/CharSequence;)Z",
            false,
            Opcodes.INVOKESTATIC,
            "(Ljava/lang/Object;)Z",
            "(Ljava/lang/String;)Z");

        assertFalse(transformed);
        List<InvokeDynamicInsnNode> indys = findInvokeDynamics(method);
        assertEquals(2, indys.size());
        assertEquals(4, indys.get(0).bsmArgs.length);
        assertEquals(stringContainsHandle, indys.get(0).bsmArgs[1]);
        assertEquals(Integer.valueOf(1), indys.get(0).bsmArgs[3]);
        assertEquals(3, indys.get(1).bsmArgs.length);
        assertEquals(stringContainsHandle, indys.get(1).bsmArgs[1]);
    }

    @Test
    public void testRegExpTransformerHandlesStringConcatInvokeDynamic() {
        ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        cw.visit(
            Opcodes.V1_8,
            Opcodes.ACC_PUBLIC,
            "net/noiraude/gtnhcredits/repository/CreditsController",
            null,
            "java/lang/Object",
            null);
        MethodVisitor mv = cw.visitMethod(
            Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC,
            "getRegexFilteredNames",
            "(Ljava/lang/String;Ljava/lang/String;)Z",
            null,
            null);
        mv.visitCode();
        mv.visitVarInsn(Opcodes.ALOAD, 0);
        mv.visitInvokeDynamicInsn(
            "makeConcatWithConstants",
            "(Ljava/lang/String;)Ljava/lang/String;",
            STRING_CONCAT_WITH_CONSTANTS,
            "prefix.\u0001");
        mv.visitVarInsn(Opcodes.ALOAD, 1);
        mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "java/lang/String", "matches", "(Ljava/lang/String;)Z", false);
        mv.visitInsn(Opcodes.IRETURN);
        mv.visitMaxs(0, 0);
        mv.visitEnd();
        cw.visitEnd();

        TransformerRegExp transformer = new TransformerRegExp();
        byte[] output = transformer.transform(cw.toByteArray());
        ClassNode classNode = readClass(output);
        MethodNode method = findMethod(classNode, "getRegexFilteredNames");
        assertNotNull(method);
        assertEquals(1, findInvokeDynamics(method).size());
        assertEquals(
            1,
            findMethodCalls(
                method,
                Opcodes.INVOKESTATIC,
                "com/asdflj/nech/utils/Match",
                "matches",
                "(Ljava/lang/String;Ljava/lang/CharSequence;)Z").size());
    }

    @Test
    public void testLateContainsTransformerHandlesWildcardAndStringConcat() {
        NechConfig.transformerLateContainsAdditionalList = new String[] { "com.example.WildcardTarget:*" };
        TransformerLateContains transformer = new TransformerLateContains();

        ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        cw.visit(Opcodes.V1_8, Opcodes.ACC_PUBLIC, "com/example/WildcardTarget", null, "java/lang/Object", null);
        MethodVisitor mv = cw.visitMethod(
            Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC,
            "search",
            "(Ljava/lang/String;Ljava/lang/String;)Z",
            null,
            null);
        mv.visitCode();
        mv.visitVarInsn(Opcodes.ALOAD, 0);
        mv.visitInvokeDynamicInsn(
            "makeConcatWithConstants",
            "(Ljava/lang/String;)Ljava/lang/String;",
            STRING_CONCAT_WITH_CONSTANTS,
            "key.\u0001");
        mv.visitVarInsn(Opcodes.ALOAD, 1);
        mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "java/lang/String", "contains", "(Ljava/lang/CharSequence;)Z", false);
        mv.visitInsn(Opcodes.IRETURN);
        mv.visitMaxs(0, 0);
        mv.visitEnd();
        cw.visitEnd();

        byte[] output = transformer.transform(cw.toByteArray());
        ClassNode classNode = readClass(output);
        MethodNode method = findMethod(classNode, "search");
        assertNotNull(method);
        assertEquals(
            1,
            findMethodCalls(
                method,
                Opcodes.INVOKESTATIC,
                "com/asdflj/nech/utils/Match",
                "contains",
                "(Ljava/lang/String;Ljava/lang/CharSequence;)Z").size());
    }

    @Test
    public void testNechClassTransformerHandlesNullBytes() {
        NechCorePlugin.INITIALIZED = true;
        NechClassTransformer transformer = new NechClassTransformer();
        assertNull(transformer.transform(SHADER_SEARCH_ENGINE_NAME, SHADER_SEARCH_ENGINE_NAME, null));
    }

    @Test
    public void testInvokeDynamicWithNullBsmOrMalformedBsmArgs() {
        MethodNode method = new MethodNode(Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC, "edgeCases", "()V", null, null);
        method.instructions.add(new InvokeDynamicInsnNode("noBsm", "()V", null, new Object[] { "a", "b", "c" }));
        method.instructions.add(new InvokeDynamicInsnNode("nullArgs", "()V", LAMBDA_METAFACTORY, (Object[]) null));
        method.instructions.add(
            new InvokeDynamicInsnNode(
                "shortArgs",
                "()V",
                LAMBDA_METAFACTORY,
                new Object[] { Type.getType("(Ljava/lang/Object;)Z"),
                    new Handle(
                        Opcodes.H_INVOKEVIRTUAL,
                        "java/lang/String",
                        "contains",
                        "(Ljava/lang/CharSequence;)Z") }));
        method.visitInsn(Opcodes.RETURN);

        boolean transformed = Transformer.transformInvoke(
            method,
            "java/lang/String",
            "contains",
            "com/asdflj/nech/utils/Match",
            "contains",
            "(Ljava/lang/String;Ljava/lang/CharSequence;)Z",
            false,
            Opcodes.INVOKESTATIC,
            "(Ljava/lang/Object;)Z",
            "(Ljava/lang/String;)Z");

        assertFalse(transformed);
    }

    @Test
    public void testTransformerStringDirectOnShaderSearchEngine() {
        TransformerString transformer = new TransformerString();
        assertTrue(transformer.accepts(SHADER_SEARCH_ENGINE_NAME));
        byte[] output = transformer.transform(buildSyntheticShaderSearchEngine());
        ClassNode classNode = readClass(output);
        MethodNode method = findMethod(classNode, "computeMatchTier");
        assertNotNull(method);
        assertEquals(
            1,
            findMethodCalls(
                method,
                Opcodes.INVOKESTATIC,
                "com/asdflj/nech/utils/Match",
                "contains",
                "(Ljava/lang/String;Ljava/lang/CharSequence;)Z").size());
    }

    private static byte[] buildSyntheticShaderSearchEngine() {
        ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        cw.visit(Opcodes.V1_8, Opcodes.ACC_PUBLIC, SHADER_SEARCH_ENGINE_INTERNAL, null, "java/lang/Object", null);

        MethodVisitor mv = cw.visitMethod(
            Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC,
            "computeMatchTier",
            "(Ljava/lang/String;Ljava/lang/String;)I",
            null,
            null);
        mv.visitCode();
        // Mirrors Angelica's `"option." + optionId + ".comment"` compiled by javac 9+
        mv.visitVarInsn(Opcodes.ALOAD, 0);
        mv.visitInvokeDynamicInsn(
            "makeConcatWithConstants",
            "(Ljava/lang/String;)Ljava/lang/String;",
            STRING_CONCAT_WITH_CONSTANTS,
            "option.\u0001.comment");
        mv.visitVarInsn(Opcodes.ALOAD, 1);
        mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "java/lang/String", "contains", "(Ljava/lang/CharSequence;)Z", false);
        mv.visitInsn(Opcodes.IRETURN);
        mv.visitMaxs(0, 0);
        mv.visitEnd();

        cw.visitEnd();
        return cw.toByteArray();
    }

    private static ClassNode readClass(byte[] bytecode) {
        ClassNode classNode = new ClassNode();
        new ClassReader(bytecode).accept(classNode, 0);
        return classNode;
    }

    private static MethodNode findMethod(ClassNode classNode, String name) {
        for (MethodNode method : classNode.methods) {
            if (name.equals(method.name)) {
                return method;
            }
        }
        return null;
    }

    private static List<InvokeDynamicInsnNode> findInvokeDynamics(MethodNode method) {
        List<InvokeDynamicInsnNode> result = new ArrayList<>();
        for (AbstractInsnNode insn = method.instructions.getFirst(); insn != null; insn = insn.getNext()) {
            if (insn instanceof InvokeDynamicInsnNode) {
                result.add((InvokeDynamicInsnNode) insn);
            }
        }
        return result;
    }

    private static List<MethodInsnNode> findMethodCalls(MethodNode method, int opcode, String owner, String name,
        String desc) {
        List<MethodInsnNode> result = new ArrayList<>();
        for (AbstractInsnNode insn = method.instructions.getFirst(); insn != null; insn = insn.getNext()) {
            if (insn instanceof MethodInsnNode) {
                MethodInsnNode call = (MethodInsnNode) insn;
                if (call.getOpcode() == opcode && owner.equals(call.owner)
                    && name.equals(call.name)
                    && desc.equals(call.desc)) {
                    result.add(call);
                }
            }
        }
        return result;
    }
}
