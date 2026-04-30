package cn.xunyu.controller;

import cn.xunyu.utils.IdFactoryUtil;
import cn.xunyu.utils.PathUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * @author xunyu
 * @description: 文件前端控制器类
 */
@RestController
@RequestMapping("/file")
public class FileController {
    
    private final static String URL = "http://localhost:21090";
    // 从配置文件中获取API路径
    @Value("${my-server.api-context-path}")
    private String API;
    
    /**
     * 文件上传接口
     * 处理普通文件上传
     *
     * @param multipartFile 上传的文件流，参数名为"file"
     * @return Map<String, Object> 返回JSON响应，包含状态码和数据
     */
    @PostMapping("/upload")
    public Map<String, Object> uploadFile (@RequestParam(
            "file") MultipartFile multipartFile) {// 获取名为"file"的上传文件
        
        // 生成唯一文件ID，避免文件名冲突
        String uuid = IdFactoryUtil.getFileId();
        // 构建新文件名：UUID + 原始文件名
        String fileName = uuid + multipartFile.getOriginalFilename();
        
        // 创建响应Map
        Map<String, Object> rep = new HashMap<>();
        try {
            // 调用文件保存方法
            if (uploadFile(multipartFile, fileName)) {
                // 保存成功，返回成功响应
                rep.put("code", 200);
                // 返回文件访问URL：基础URL + API路径 + 文件访问接口 + 文件名参数
                rep.put("data",
                        URL + API + "/file/getFile?fileName=" + fileName);
                return rep;
            }
        } catch (IOException e) {
            // 捕获IO异常，返回失败响应
            rep.put("code", 400);
            rep.put("msg", "文件上传异常");
            return rep;
        }
        // 文件保存失败（非异常情况），返回失败响应
        rep.put("code", 400);
        rep.put("msg", "文件上传异常");
        return rep;
    }
    
    /**
     * 视频上传接口
     * 处理视频文件上传
     * 注意：这个方法和uploadFile几乎相同，只是返回的URL格式不同
     *
     * @param multipartFile 上传的视频文件流
     * @return Map<String, Object> 返回JSON响应
     */
    @PostMapping("/video/upload")
    public Map<String, Object> videoUpload (
            @RequestParam("file") MultipartFile multipartFile) {
        // 同样生成唯一文件名
        String uuid = IdFactoryUtil.getFileId();
        String fileName = uuid + multipartFile.getOriginalFilename();
        // 创建响应Map
        Map<String, Object> rep = new HashMap<>();
        
        try {
            if (uploadFile(multipartFile, fileName)) {
                rep.put("code", 200);
                // 注意：这里返回的URL不包含基础URL，只有API路径
                rep.put("data", API + "/file/getFile?fileName=" + fileName);
                return rep;
            }
        } catch (IOException e) {
            rep.put("code", 400);
            rep.put("msg", "文件上传异常");
            return rep;
        }
        rep.put("code", 400);
        rep.put("msg", "文件上传异常");
        return rep;
    }
    
    /**
     * 文件下载/查看接口
     * 通过文件名获取文件内容
     * GET请求：/file/getFile?fileName=xxx
     *
     * @param imageName 文件名
     * @param response  HTTP响应对象，用于输出文件内容
     * @throws IOException 文件操作异常
     */
    @GetMapping("/getFile")
    public void getImage (@RequestParam("fileName") String imageName,
                          HttpServletResponse response) throws IOException {
        // 构建文件目录路径
        File fileDir = new File(PathUtils.getClassLoadRootPath() + "/pic");
        // 构建完整文件路径
        File image = new File(fileDir.getAbsolutePath() + "/" + imageName);
        
        // 检查文件是否存在
        if (image.exists()) {
            
            // 创建文件输入流读取文件
            FileInputStream fileInputStream = new FileInputStream(image);
            
            // 创建字节数组，大小为文件可用字节数
            byte[] bytes = new byte[fileInputStream.available()];
            
            // 读取文件内容到字节数组，如果读取到数据则处理
            if (fileInputStream.read(bytes) > 0) {
                // 获取HTTP响应输出流
                OutputStream outputStream = response.getOutputStream();
                // 将文件字节写入响应输出流
                outputStream.write(bytes);
                outputStream.close();
            }
            fileInputStream.close();
        }
    }
    
    /**
     * 核心文件保存方法
     * 将上传的文件保存到服务器指定目录
     *
     * @param multipartFile Spring文件上传对象，包含文件数据
     * @param fileName      要保存的文件名
     * @return boolean 保存成功返回true，失败返回false
     * @throws IOException 文件操作可能抛出IO异常
     */
    public static boolean uploadFile (MultipartFile multipartFile,
                                    String fileName) throws IOException {
        // 构建文件保存路径
        File fileDir = new File(PathUtils.getClassLoadRootPath() + "/pic");
        // 检查目录是否存在，不存在则创建
        if (!fileDir.exists()) {
            if (!fileDir.mkdirs()) {
                return false;
            }
        }
        // 构建完整文件路径：目录绝对路径 + 文件名
        File file = new File(fileDir.getAbsolutePath() + "/" + fileName);
        // 如果文件已存在，先删除旧文件
        if (file.exists()) {
            if (!file.delete()) {
                return false;
            }
        }
        
        // 创建新文件，成功则将上传的文件内容传输到新文件
        if (file.createNewFile()) {
            multipartFile.transferTo(file);
            return true;
        }
        return false;
    }
    
}

