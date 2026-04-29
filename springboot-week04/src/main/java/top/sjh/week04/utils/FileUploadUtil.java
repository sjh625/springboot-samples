package top.sjh.week04.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;
import top.sjh.week04.exception.BusinessException;

import java.io.File;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.Set;
import java.util.UUID;

@Slf4j
public class FileUploadUtil {

    // 固定保存到 target/classes/static/upload/ （绝对正确）
    private static final String UPLOAD_DIR;

    static {
        try {
            // 获取编译后的 classes 路径
            String path = FileUploadUtil.class.getResource("/").getPath();
            // 解决 Windows 中文乱码
            path = URLDecoder.decode(path, "UTF-8");
            // 拼接目标路径
            UPLOAD_DIR = path + "static/upload/";

            File dir = new File(UPLOAD_DIR);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            log.info("文件上传目录：{}", UPLOAD_DIR);
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException("路径初始化失败", e);
        }
    }

    // 允许的文件类型
    private static final Set<String> ALLOWED_TYPES = Set.of(
            ".jpg", ".jpeg", ".png", ".gif", ".bmp", ".webp"
    );

    public static String upload(MultipartFile file) {
        try {
            if (file.isEmpty()) {
                throw new BusinessException(400, "文件不能为空");
            }

            String originalFilename = file.getOriginalFilename();
            String suffix = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();

            if (!ALLOWED_TYPES.contains(suffix)) {
                throw new BusinessException(400, "不支持的文件类型");
            }

            // 生成新文件名
            String fileName = UUID.randomUUID() + suffix;
            File dest = new File(UPLOAD_DIR, fileName);
            file.transferTo(dest);

            return fileName;
        } catch (Exception e) {
            log.error("文件上传失败", e);
            throw new RuntimeException("文件上传失败");
        }
    }
}