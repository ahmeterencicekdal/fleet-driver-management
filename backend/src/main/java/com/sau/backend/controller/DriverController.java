package com.sau.backend.controller;

import com.sau.backend.model.Driver;
import com.sau.backend.repository.DriverRepository;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.FSDataInputStream;
import org.apache.hadoop.fs.FSDataOutputStream;
import org.apache.hadoop.fs.FileSystem;
import org.apache.hadoop.fs.Path;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/drivers")
@CrossOrigin(origins = "*")
public class DriverController {

    @Autowired
    DriverRepository repo;

    private final String HDFS_URI = "hdfs://localhost:9000";
    private final String HDFS_DIR = "/drivers/";

    // HDFS Bağlantısı oluşturan yardımcı metot
    private FileSystem getHdfs() throws Exception {
        Configuration conf = new Configuration();
        conf.set("fs.defaultFS", HDFS_URI);
        System.setProperty("HADOOP_USER_NAME", "AhmetEren");
        return FileSystem.get(new URI(HDFS_URI), conf);
    }

    // HDFS'e dosya yükleyen yardımcı metot
    private String uploadToHdfs(MultipartFile file) throws Exception {
        String filename = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        FileSystem fs = getHdfs();
        Path hdfsPath = new Path(HDFS_DIR + filename);

        try (InputStream is = file.getInputStream();
             FSDataOutputStream os = fs.create(hdfsPath, true)) {
            IOUtils.copy(is, os);
        }
        return filename;
    }

    // 1. READ: İlk çağrıda DB'den okur ve Redis'e yazar. Sonraki çağrılarda direkt Redis'ten getirir!
    @GetMapping
    @Cacheable(value = "drivers")
    public List<Driver> getAll() {
        System.out.println("--- VERİTABANINDAN (POSTGRESQL) Alinyor VE REDIS'E yaziliyor ---");
        return repo.findAll();
    }

    // 2. CREATE: Yeni sürücü eklenince resmi HDFS'e atar, Redis cache'ini temizler ki güncel liste çekilsin
    @PostMapping
    @CacheEvict(value = {"drivers", "assignments"}, allEntries = true)
    public Driver create(
            @RequestParam("name") String name,
            @RequestParam("address") String address,
            @RequestParam("phone") String phone,
            @RequestParam(value = "file", required = false) MultipartFile file) throws Exception {

        Driver d = new Driver();
        d.setName(name);
        d.setAddress(address);
        d.setPhone(phone);

        if (file != null && !file.isEmpty()) {
            String filename = uploadToHdfs(file);
            d.setImageName(filename);
        }

        return repo.save(d);
    }

    // 3. UPDATE: Güncelleme yapılınca resmi HDFS'e atar ve Redis cache'ini sıfırlar
    @PutMapping("/{id}")
    @CacheEvict(value = {"drivers", "assignments"}, allEntries = true)
    public Driver update(
            @PathVariable Integer id,
            @RequestParam("name") String name,
            @RequestParam("address") String address,
            @RequestParam("phone") String phone,
            @RequestParam(value = "file", required = false) MultipartFile file) throws Exception {

        Driver d = repo.findById(id).orElseThrow();
        d.setName(name);
        d.setAddress(address);
        d.setPhone(phone);

        if (file != null && !file.isEmpty()) {
            String filename = uploadToHdfs(file);
            d.setImageName(filename);
        }

        return repo.save(d);
    }

    // 4. DELETE: Kayıt silinince Redis cache'ini sıfırlar
    @DeleteMapping("/{id}")
    @CacheEvict(value = {"drivers", "assignments"}, allEntries = true)
    public void delete(@PathVariable Integer id) {
        repo.deleteById(id);
    }

    // 5. HDFS'TEN RESİM OKUMA: React'ta <img src="http://localhost:8080/api/drivers/images/dosyaAdi.jpg" /> ile kullanılır
    @GetMapping("/images/{filename:.+}")
    public ResponseEntity<byte[]> getImage(@PathVariable String filename) {
        try {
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
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}