package com.example.demo.Controller;

import com.example.demo.Dtos.FileDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.List;

// =======================================
// 파일 업로드, 다운로드 컨트롤러
// 단일, 다중, DTO 업로드와 목록, 다운로드를 처리
// =======================================

@Controller
@Slf4j
@RequestMapping("/file")
public class FileUpDownloadController {

    // 업로드 파일을 저장할 폴더. 리눅스는 ROOT_PATH 를 "/" 로 바꿔야 함 -> 최종 경로는 c 드라이브의 upload 폴더
    private String ROOT_PATH = "c:";
    private String UPLOAD_PATH = "upload";

    // 업로드 폴더 경로를 만들고, 폴더가 없으면 생성함
    private String uploadDir() {
        String uploadPath = ROOT_PATH + File.separator + UPLOAD_PATH + File.separator;
        File dir = new File(uploadPath);
        if(!dir.exists())
            dir.mkdirs();
        return uploadPath;
    }

    // 파일 하나를 저장함. 원본 파일 이름에 경로(../)가 섞여 있어도 이름 부분만 쓰도록 getName 으로 걸러냄
    private void saveFile(String uploadPath, MultipartFile file) throws IOException {
        System.out.println("FILE NAME : " + file.getOriginalFilename());
        System.out.println("FILE SIZE : " + file.getSize()+" Byte");
        String filename = new File(file.getOriginalFilename()).getName();
        // transferTo : 업로드된 임시 파일을 지정한 위치로 옮겨 저장함
        file.transferTo(new File(uploadPath, filename));
    }

    // 업로드 화면. 반환 타입이 void 이므로 templates/file/upload.html 이 열림
    @GetMapping("/upload")
    public void upload(){
        log.info("GET /file/upload...");
    }

    // 단일 파일 업로드 : 폼 입력 name 과 같은 이름(file)의 MultipartFile 로 받음
    @PostMapping("/upload")
    @ResponseBody
    public void upload_post(@RequestParam("file") MultipartFile file) throws IOException {
        log.info("POST /file/upload..." + file);
        saveFile(uploadDir(), file);
    }

    // 다중 파일 업로드 : 같은 이름의 input(multiple)이 여러 개 오면 MultipartFile 배열로 받음
    @PostMapping("/uploads")
    @ResponseBody
    public void upload_posts(@RequestParam("files") MultipartFile[] files) throws IOException {
        log.info("POST /file/uploads..." + files);
        String uploadPath = uploadDir();
        for(MultipartFile file : files){
            saveFile(uploadPath, file);
        }
    }

    // DTO 로 받기 : 파일과 일반 입력 값(id, category)을 한 번에 받음. DTO 의 필드 이름을 폼 입력 name 과 같게 함
    @PostMapping("/upload_dto")
    @ResponseBody
    public void upload_post_dto(FileDTO dto) throws IOException {
        log.info("POST /file/upload_dto..." + dto);
        String uploadPath = uploadDir();
        for(MultipartFile file : dto.getFiles()){
            saveFile(uploadPath, file);
        }
    }

    // 업로드한 파일 목록 : 폴더의 파일 이름을 모아 화면에 전달
    @GetMapping("/list")
    public void list(Model model){
        log.info("GET /file/list");
        File baseDir = new File(uploadDir());
        File [] lists = baseDir.listFiles();

        List<String> fileList = new ArrayList<>();
        if(lists != null) {
            for(File item : lists){
                fileList.add(item.getName());
            }
        }
        model.addAttribute("fileList",fileList);
    }

    // 다운로드 : 파일을 응답 본문으로 보내고, Content-Disposition: attachment 헤더로 브라우저가 저장하게 함
    // FileSystemResource : 파일 시스템의 특정 파일을 가리키는 Resource
    @GetMapping(value = "/download", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    @ResponseBody
    public ResponseEntity<Resource> download(@RequestParam("filename") String filename) throws UnsupportedEncodingException {
        log.info("GET /file/download..." + filename);
        // 경로를 거슬러 올라가는 값(../)을 막기 위해 이름 부분만 사용
        String safeName = new File(filename).getName();
        String path = uploadDir() + safeName;
        Resource resource = new FileSystemResource(path);

        HttpHeaders headers = new HttpHeaders();
        // 헤더는 ISO-8859-1 로 보내야 해서, 한글 파일 이름이 깨지지 않도록 UTF-8 바이트를 ISO-8859-1 문자열로 바꿔 넣음
        headers.add("Content-Disposition","attachment; filename="+new String(safeName.getBytes("UTF-8"), "ISO-8859-1"));
        // 본문(파일), 헤더, 상태코드를 함께 응답
        return new ResponseEntity<Resource>(resource, headers, HttpStatus.OK);
    }
}
