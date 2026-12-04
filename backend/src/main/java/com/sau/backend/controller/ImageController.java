package com.sau.backend.controller;

import org.apache.commons.io.IOUtils;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.*;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/images")
@CrossOrigin(origins = "*")
public class ImageController {

    private final String HDFS_URI = "hdfs://localhost:9000";
    private final String HDFS_DIR = "/drivers/";

    private FileSystem getHdfs() throws Exception {
        Configuration conf = new Configuration();
        conf.set("fs.defaultFS", HDFS_URI);
        System.setProperty("HADOOP_USER_NAME", "AhmetEren");
        return FileSystem.get(new URI(HDFS_URI), conf);
    }

    @PostMapping("/upload")
    public ResponseEntity<String> upload(@RequestParam("file") MultipartFile file) throws Exception {
        String filename = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        FileSystem fs = getHdfs();
        Path hdfsPath = new Path(HDFS_DIR + filename);

        try (InputStream is = file.getInputStream();
             FSDataOutputStream os = fs.create(hdfsPath, true)) {
            IOUtils.copy(is, os);
        }
        return ResponseEntity.ok(filename);
    }

    @GetMapping("/download/{filename:.+}")
    public ResponseEntity<Resource> download(@PathVariable String filename) throws Exception {
        FileSystem fs = getHdfs();
        Path hdfsPath = new Path(HDFS_DIR + filename);
        if (!fs.exists(hdfsPath)) {
            return ResponseEntity.notFound().build();
        }
        try (FSDataInputStream is = fs.open(hdfsPath)) {
            byte[] bytes = IOUtils.toByteArray(is);
            ByteArrayResource resource = new ByteArrayResource(bytes);
            return ResponseEntity.ok()
                    .header("Content-Disposition", "inline; filename=" + filename)
                    .contentType(MediaType.IMAGE_JPEG)
                    .body(resource);
        }
    }

    //
    @GetMapping("/{filename:.+}")
    public ResponseEntity<byte[]> viewImage(@PathVariable String filename) throws Exception {
        FileSystem fs = getHdfs();
        Path hdfsPath = new Path(HDFS_DIR + filename);
        if (!fs.exists(hdfsPath)) {
            return ResponseEntity.notFound().build();
        }
        try (FSDataInputStream is = fs.open(hdfsPath)) {
            byte[] bytes = IOUtils.toByteArray(is);
            return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_JPEG)
                    .body(bytes);
        }
    }

    @GetMapping("/list")
    public ResponseEntity<List<String>> list() throws Exception {
        FileSystem fs = getHdfs();
        Path dirPath = new Path(HDFS_DIR);
        List<String> fileNames = new ArrayList<>();

        if (fs.exists(dirPath)) {
            FileStatus[] statuses = fs.listStatus(dirPath);
            for (FileStatus status : statuses) {
                fileNames.add(status.getPath().getName());
            }
        }
        return ResponseEntity.ok(fileNames);
    }
}