package antlr;

import org.bytedeco.javacpp.BytePointer;
import org.bytedeco.llvm.LLVM.LLVMModuleRef;
import org.bytedeco.llvm.LLVM.LLVMTargetDataRef;
import org.bytedeco.llvm.LLVM.LLVMTargetMachineRef;
import org.bytedeco.llvm.LLVM.LLVMTargetRef;

import static org.bytedeco.llvm.global.LLVM.*;

public class TargetEmitter {

    public static final String DEFAULT_TRIPLE   = "riscv64-unknown-elf";
    public static final String DEFAULT_FEATURES = "+m";

    private static boolean inited = false;

    private static void initTarget() {
        if (inited) return;
        LLVMInitializeRISCVTargetInfo();
        LLVMInitializeRISCVTarget();
        LLVMInitializeRISCVTargetMC();
        LLVMInitializeRISCVAsmPrinter();
        LLVMInitializeRISCVAsmParser();
        inited = true;
    }

    public static boolean emit(LLVMModuleRef module, String baseName) {
        return emit(module, baseName, DEFAULT_TRIPLE, DEFAULT_FEATURES);
    }

    public static boolean emit(LLVMModuleRef module, String baseName, String triple, String features) {
        initTarget();

        LLVMTargetRef targetRef = new LLVMTargetRef();
        BytePointer err = new BytePointer();
        if (LLVMGetTargetFromTriple(new BytePointer(triple), targetRef, err) != 0) {
            System.err.println("[Target] 找不到目标 " + triple + " : " + (err.isNull() ? "" : err.getString()));
            return false;
        }

        // 建 RISC-V TargetMachine（cpu 用默认 ""，features 决定指令集扩展）
        LLVMTargetMachineRef tm = LLVMCreateTargetMachine(targetRef, triple, "", features,
                LLVMCodeGenLevelDefault, LLVMRelocStatic, LLVMCodeModelDefault);

        // 把 triple 和 data layout 写进 module（代码生成必需）
        LLVMSetTarget(module, triple);
        LLVMTargetDataRef td = LLVMCreateTargetDataLayout(tm);
        LLVMSetDataLayout(module, LLVMCopyStringRepOfTargetData(td).getString());

        // 输出 RISC-V 汇编 .s
        String sFile = baseName + ".s";
        BytePointer e1 = new BytePointer();
        int rc1 = LLVMTargetMachineEmitToFile(tm, module, new BytePointer(sFile), LLVMAssemblyFile, e1);
        if (rc1 != 0) {
            System.err.println("[Target] 生成 " + sFile + " 失败: " + (e1.isNull() ? "" : e1.getString()));
        }

        // 输出 RISC-V 目标文件 .o（ELF）
        String oFile = baseName + ".o";
        BytePointer e2 = new BytePointer();
        int rc2 = LLVMTargetMachineEmitToFile(tm, module, new BytePointer(oFile), LLVMObjectFile, e2);
        if (rc2 != 0) {
            System.err.println("[Target] 生成 " + oFile + " 失败: " + (e2.isNull() ? "" : e2.getString()));
        }

        LLVMDisposeTargetMachine(tm);
        return rc1 == 0 && rc2 == 0;
    }
}