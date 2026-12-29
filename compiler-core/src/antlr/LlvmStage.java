package antlr;

import org.bytedeco.javacpp.BytePointer;
import org.bytedeco.llvm.LLVM.LLVMModuleRef;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import static org.bytedeco.llvm.global.LLVM.*;

/** LLVM 相关的小工具：IR 文本、校验、目标代码（经 ASCII 临时目录，避开 Windows 中文路径问题）。 */
public final class LlvmStage {

    private LlvmStage() {}

    public static String printModule(LLVMModuleRef m) {
        BytePointer p = LLVMPrintModuleToString(m);
        try {
            return p.getString().replace("\r\n", "\n");
        } finally {
            LLVMDisposeMessage(p);
        }
    }

    /** 返回 null 表示 verifier 通过，否则返回其报告。 */
    public static String verify(LLVMModuleRef m) {
        BytePointer err = new BytePointer();
        int rc = LLVMVerifyModule(m, LLVMReturnStatusAction, err);
        if (rc == 0) return null;
        String msg = err.isNull() ? "LLVMVerifyModule 失败" : err.getString();
        return msg.isBlank() ? "LLVMVerifyModule 失败" : msg.trim();
    }

    /** 生成 out.s / out.o 到 outDir；任一失败返回 false。 */
    public static boolean emitTarget(LLVMModuleRef m, Path outDir, String triple, String features)
            throws IOException {
        Path tmp = Files.createTempDirectory("cymbol-");
        try {
            boolean ok = TargetEmitter.emit(m, tmp.resolve("out").toString(), triple, features);
            for (String ext : new String[]{".s", ".o"}) {
                Path f = tmp.resolve("out" + ext);
                if (Files.exists(f)) {
                    Files.copy(f, outDir.resolve("out" + ext), StandardCopyOption.REPLACE_EXISTING);
                }
            }
            return ok && Files.exists(outDir.resolve("out.s")) && Files.exists(outDir.resolve("out.o"));
        } finally {
            for (String ext : new String[]{".s", ".o"}) Files.deleteIfExists(tmp.resolve("out" + ext));
            Files.deleteIfExists(tmp);
        }
    }
}
