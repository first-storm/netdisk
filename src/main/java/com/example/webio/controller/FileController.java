package com.example.webio.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.net.URLEncoder;
import java.util.*;

@RestController
@CrossOrigin
public class FileController {

    @Value("${file.path}")
    private String path;

    /* ---------- 上传 ---------- */
    @PostMapping("/upload")
    public String upload(@RequestParam("files") MultipartFile[] files,
                         @RequestParam("uid") String uid,
                         @RequestParam(value = "subdir", required = false) String subdir) throws IOException {

        if (files == null || files.length == 0) return "空文件！";

        /* 1. 读老数据 */
        // 读取现有映射
        File metaFile = new File(path, "upload.json");
        ObjectMapper mapper = new ObjectMapper();
        Map<String, String> meta =
                (!metaFile.exists() || metaFile.length() == 0)
                        ? new HashMap<>()
                        : mapper.readValue(metaFile, Map.class);

        /* 写完记得保存 */
        mapper.writeValue(metaFile, meta);

        File base = new File(path, subdir == null ? "" : subdir);
        if (!base.exists()) base.mkdirs();

        for (MultipartFile f : files) {
            if (f.isEmpty()) continue;
            String name = f.getOriginalFilename();
            File dest = new File(base, name);
            if (dest.exists()) return "文件已存在";

            f.transferTo(dest);

            /* 2. 以 “subdir/filename” 作为 key，记录 UID */
            String key = (subdir == null ? "" : subdir + "/") + name;
            meta.put(key, uid);
        }

        /* 3. 写回磁盘 */
        new ObjectMapper().writeValue(metaFile, meta);
        return "success";
    }

    /* ---------- 下载 ---------- */
    @GetMapping("/download")
    public ResponseEntity<Resource> download(@RequestParam("filename") String filename,
                                             @RequestParam(value = "subdir", required = false) String subdir) throws Exception {
        File file = new File(path, (subdir == null ? "" : subdir) + "/" + filename);
        if (!file.exists()) return ResponseEntity.notFound().build();
        Resource res = new UrlResource(file.toURI());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment;filename*=UTF-8''" + URLEncoder.encode(filename, "UTF-8"))
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(res);
    }

    /* ---------- 目录/文件列表 ---------- */
    @GetMapping("/list")
    public List<Map<String, Object>> list(@RequestParam(value = "subdir", required = false) String subdir) {
        File dir = new File(path, subdir == null ? "" : subdir);
        File[] all = dir.listFiles();
        if (all == null) return Collections.emptyList();

        List<Map<String, Object>> list = new ArrayList<>();
        for (File f : all) {
            Map<String, Object> m = new HashMap<>();
            m.put("name", f.getName());
            m.put("size", f.isFile() ? f.length() : 0L);
            m.put("type", f.isDirectory() ? "dir" : "file");
            m.put("path", (subdir == null ? "" : subdir + "/") + f.getName());
            list.add(m);
        }
        list.sort(
                Comparator.<Map<String, Object>, Integer>comparing(o -> "dir".equals(o.get("type")) ? 0 : 1)
                        .thenComparing(o -> (String) o.get("name"))
        );
        return list;
    }
}