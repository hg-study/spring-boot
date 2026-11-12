package com.example.demo.ExternalApi.C03Kakao;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.Date;
import java.util.stream.Collectors;

// =======================================
// 카카오 로그인
// 카카오 OAuth2 로그인, 메시지, 친구 API
// =======================================

// 카카오 로그인(OAuth2) 직접 구현과 카카오톡 메시지, 친구 API. client-id 는 카카오 개발자 사이트의 REST API 키로 설정 파일(kakao.client-id)에서 읽음
// 흐름: /login -> 카카오 인증 화면 -> /callback(인가 코드) -> 코드로 토큰 요청 -> 토큰으로 프로필 요청
// 주의: 토큰과 프로필을 필드에 저장하는데 컨트롤러는 모든 사용자가 공유하므로 실습용 코드임. 실제 서비스는 세션에 저장해야 함
@Controller
@Slf4j
@RequestMapping("/Kakao")
public class KakaoLoginController {

    // http://127.0.0.1:8080/Kakao/login

    @Value("${kakao.client-id}")
    private String CLIENT_ID;

    // 카카오 개발자 사이트에 등록한 redirect URI 와 같아야 함
    private String REDIRECT_URI="http://localhost:8080/Kakao/callback";
    private String LOGOUT_REDIRECT_URI="http://localhost:8080/Kakao/login";

    private KakaoTokenResponse kakaoTokenResponse;
    private KakaoProfileResponse kakaoProfileResponse;
    private KakaoFriendsResponse kakaoFriendsResponse;

    // 1) 카카오 인증 화면으로 이동
    @GetMapping("/login")
    public String login(){
        log.info("GET /login....");
        return "redirect:https://kauth.kakao.com/oauth/authorize?client_id="+CLIENT_ID+"&redirect_uri="+REDIRECT_URI+"&response_type=code";
    }
    // 2) 로그인 후 카카오가 인가 코드(code)를 붙여 호출하는 주소. 코드를 토큰으로 교환함
    @GetMapping("/callback")
    public String callback(String code){
        log.info("GET /Kakao/callback..." + code);

        // 요청 주소와 파라미터 준비
        String url = "https://kauth.kakao.com/oauth/token";

        MultiValueMap<String,String> params = new LinkedMultiValueMap<>();
        params.add("grant_type","authorization_code");
        params.add("client_id",CLIENT_ID);
        params.add("redirect_uri",REDIRECT_URI);
        params.add("code",code);

        // 요청 헤더
        HttpHeaders header = new HttpHeaders();
        header.add("Content-Type","application/x-www-form-urlencoded;charset=utf-8");

        // 요청 엔터티 = 헤더 + 본문
        HttpEntity< MultiValueMap<String,String> > entity = new HttpEntity<>(params,header);

        // 응답 = 요청 (RestTemplate)
        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<KakaoTokenResponse> response =
                restTemplate.exchange(url, HttpMethod.POST,entity,KakaoTokenResponse.class);

        this.kakaoTokenResponse = response.getBody();

        return "redirect:/Kakao";
    }

    // 3) 액세스 토큰을 Bearer 헤더에 담아 사용자 정보를 요청하고 화면에 전달
    @GetMapping
    public String main(Model model){
        log.info("GET /Kakao..." + this.kakaoTokenResponse);

        // 요청 주소와 파라미터 준비
        String url = "https://kapi.kakao.com/v2/user/me";

//        MultiValueMap<String,String> params = new LinkedMultiValueMap<>();
//        params.add("","");
//        params.add("","");
//        params.add("","");
//        params.add("","");

        // 요청 헤더
        HttpHeaders header = new HttpHeaders();
        header.add("Authorization","Bearer "+kakaoTokenResponse.getAccess_token());
        header.add("Content-Type","application/x-www-form-urlencoded;charset=utf-8");

        // 요청 엔터티 = 헤더 + 본문
        HttpEntity entity = new HttpEntity(header);

        // 응답 = 요청 (RestTemplate)
        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<KakaoProfileResponse> response = restTemplate.exchange(url, HttpMethod.GET,entity,KakaoProfileResponse.class);
        System.out.println(response.getBody());
        this.kakaoProfileResponse = response.getBody();

        model.addAttribute("kakaoProfileResponse",this.kakaoProfileResponse);
        model.addAttribute("profile_images",kakaoProfileResponse.getProperties().getProfile_image());

        return "Kakao/main";
    }

    // 로그아웃 방식 1 : 카카오 API 로 토큰을 만료시킴 (카카오 계정 로그인 상태는 유지됨)
    @GetMapping("/logout1")
    public String logout1(){
        //DOCS : https://developers.kakao.com/docs/ko/kakaologin/rest-api#logout
        log.info("GET /logout1");
        // 요청 주소와 파라미터 준비
        String url = "https://kapi.kakao.com/v1/user/logout";

        MultiValueMap<String,String> params = new LinkedMultiValueMap<>();
        params.add("","");

        // 요청 헤더
        HttpHeaders header = new HttpHeaders();
        header.add("Authorization","Bearer "+kakaoTokenResponse.getAccess_token());
        header.add("Content-Type","application/x-www-form-urlencoded;charset=utf-8");

        // 요청 엔터티 = 헤더 + 본문
        HttpEntity< MultiValueMap<String,String> > entity = new HttpEntity<>(params,header);

        // 응답 = 요청 (RestTemplate)
        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST,entity,String.class);

        return "redirect:/Kakao/login";
    }
    // 로그아웃 방식 2 : 연결 끊기(unlink). 서비스와 카카오 계정의 연결 자체를 해제함
    @GetMapping("/logout2")
    public String logout2(){
        log.info("GET /logout2");

        // 요청 주소와 파라미터 준비
        String url = "https://kapi.kakao.com/v1/user/unlink";

        MultiValueMap<String,String> params = new LinkedMultiValueMap<>();
        params.add("","");

        // 요청 헤더
        HttpHeaders header = new HttpHeaders();
        header.add("Authorization","Bearer "+kakaoTokenResponse.getAccess_token());
        header.add("Content-Type","application/x-www-form-urlencoded;charset=utf-8");

        // 요청 엔터티 = 헤더 + 본문
        HttpEntity< MultiValueMap<String,String> > entity = new HttpEntity<>(params,header);

        // 응답 = 요청 (RestTemplate)
        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST,entity,String.class);

        return "redirect:/Kakao/login";
    }
    // 로그아웃 방식 3 : 카카오 계정 로그아웃. 카카오 로그아웃 주소로 이동했다가 logout_redirect_uri 로 돌아옴
    @GetMapping("/logout3")
    public String logout3(){
        log.info("GET /logout3");

        return "redirect:https://kauth.kakao.com/oauth/logout?client_id="+CLIENT_ID+"&logout_redirect_uri="+LOGOUT_REDIRECT_URI;

    }

    // 카카오톡 메시지 : 메시지 전송 권한(talk_message)을 추가로 동의받아야 함
    @GetMapping("/message")
    public void message_page (){
        log.info("GET /Kakao/message...");
    }
    @GetMapping("/getMessageCode")
    public String getMessageCode(){
        log.info("GET /Kakao/getMessageCode....");
        return "redirect:https://kauth.kakao.com/oauth/authorize?client_id="+CLIENT_ID+"&redirect_uri="+REDIRECT_URI+"&response_type=code&scope=talk_message,friends";
    }

    // 나에게 보내기. template_object 는 메시지 형식을 JSON 문자열로 만든 값
    @GetMapping("/message/me/{message}")
    @ResponseBody
    public void message_me(@PathVariable String message){

        //DOC : https://developers.kakao.com/docs/ko/kakaotalk-message/rest-api
        log.info("GET /Kakao/message/me...{}",message);
        // 요청 주소와 파라미터 준비
        String url = "https://kapi.kakao.com/v2/api/talk/memo/default/send";

        MultiValueMap<String,String> params = new LinkedMultiValueMap<>();

        JSONObject template_object = new JSONObject();
        template_object.put("object_type","text");
        template_object.put("text",message);
        template_object.put("link",new JSONObject());
        template_object.put("button_title",".");

        params.add("template_object",template_object.toJSONString());

        // 요청 헤더
        HttpHeaders header = new HttpHeaders();
        header.add("Authorization","Bearer "+kakaoTokenResponse.getAccess_token());
        header.add("Content-Type","application/x-www-form-urlencoded;charset=utf-8");

        // 요청 엔터티 = 헤더 + 본문
        HttpEntity< MultiValueMap<String,String> > entity = new HttpEntity<>(params,header);

        // 응답 = 요청 (RestTemplate)
        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST,entity,String.class);

    }

    // 친구 목록 조회 (친구 목록 권한과 친구도 서비스에 동의한 사용자여야 함)
    @GetMapping("/friends")
    @ResponseBody
    public void getFriends(){
        log.info("GET /Kakao/friends...");

        // 요청 주소와 파라미터 준비
        String url = "https://kapi.kakao.com/v1/api/talk/friends";

        MultiValueMap<String,String> params = new LinkedMultiValueMap<>();

        // 요청 헤더
        HttpHeaders header = new HttpHeaders();
        header.add("Authorization","Bearer "+kakaoTokenResponse.getAccess_token());

        // 요청 엔터티 = 헤더 + 본문
        HttpEntity entity = new HttpEntity<>(header);

        // 응답 = 요청 (RestTemplate)
        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<KakaoFriendsResponse> response = restTemplate.exchange(url, HttpMethod.GET,entity,KakaoFriendsResponse.class);
        System.out.println(response.getBody());
        this.kakaoFriendsResponse = response.getBody();

    }

    // 친구에게 보내기. 조회한 친구들의 uuid 를 배열로 만들어 receiver_uuids 로 보냄
    @GetMapping("/message/friends/{message}")
    @ResponseBody
    public void message_friends(@PathVariable String message){

        //DOC : https://developers.kakao.com/docs/ko/kakaotalk-message/rest-api
        log.info("GET /Kakao/message/friends...{}",message);
        // 요청 주소와 파라미터 준비
        String url = "https://kapi.kakao.com/v1/api/talk/friends/message/default/send";

        MultiValueMap<String,Object> params = new LinkedMultiValueMap<>();

        String[] uuids =  kakaoFriendsResponse       .getElements()
                .stream()
                .map((el)->{return el.getUuid();})
                .collect(Collectors.toList())
                .toArray(String[]::new);

        JSONArray receiver_uuids = new JSONArray(); // [{},{}]
        for(String uuid : uuids){
            receiver_uuids.add(uuid);
        }
        params.add("receiver_uuids",receiver_uuids.toString());

        JSONObject template_object = new JSONObject();
        template_object.put("object_type","text");
        template_object.put("text",message);
        template_object.put("link",new JSONObject());
        template_object.put("button_title",".");

        params.add("template_object",template_object.toJSONString());

        // 요청 헤더
        HttpHeaders header = new HttpHeaders();
        header.add("Authorization","Bearer "+kakaoTokenResponse.getAccess_token());
        header.add("Content-Type","application/x-www-form-urlencoded;charset=utf-8");

        // 요청 엔터티 = 헤더 + 본문
        HttpEntity< MultiValueMap<String,Object> > entity = new HttpEntity<>(params,header);

        // 응답 = 요청 (RestTemplate)
        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST,entity,String.class);

    }

    // 응답 JSON 구조에 맞춘 클래스들 (JSON 키 이름과 필드 이름이 같아야 자동으로 채워짐)
    //---------------------------------------
    //KAKAO ACCESS TOKEN CLASS
    //---------------------------------------
    @Data
    private static class KakaoTokenResponse{
        public String access_token;
        public String token_type;
        public String refresh_token;
        public int expires_in;
        public String scope;
        public int refresh_token_expires_in;
    }
    //---------------------------------------
    //KAKAO PROFILE CLASS
    //---------------------------------------
    @Data
    private static class KakaoAccount{
        public boolean profile_nickname_needs_agreement;
        public boolean profile_image_needs_agreement;
        public Profile profile;
        public boolean has_email;
        public boolean email_needs_agreement;
        public boolean is_email_valid;
        public boolean is_email_verified;
        public String email;
    }
    @Data
    private static class Profile{
        public String nickname;
        public String thumbnail_image_url;
        public String profile_image_url;
        public boolean is_default_image;
        public boolean is_default_nickname;
    }
    @Data
    private static class Properties{
        public String nickname;
        public String profile_image;
        public String thumbnail_image;
    }
    @Data
    private static class KakaoProfileResponse{
        public long id;
        public Date connected_at;
        public Properties properties;
        public KakaoAccount kakao_account;
    }

    //---------------------------------------
    //KAKAO FRIENDS CLASS
    //---------------------------------------
    @Data
    private static class Element{
        public String profile_nickname;
        public String profile_thumbnail_image;
        public boolean allowed_msg;
        public Object id;
        public String uuid;
        public boolean favorite;
    }
    @Data
    private static class KakaoFriendsResponse{
        public ArrayList<Element> elements;
        public int total_count;
        public Object after_url;
        public int favorite_count;
    }

}
