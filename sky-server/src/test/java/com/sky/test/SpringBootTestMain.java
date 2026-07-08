package com.sky.test;

import com.sky.config.WebSocketConfiguration;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.apache.ibatis.mapping.Environment;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.concurrent.TimeUnit;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class SpringBootTestMain {


    @Autowired
    private RedisTemplate redisTemplate;

    @Test
    public void test1() {
        System.out.println(redisTemplate.getKeySerializer());
        redisTemplate.opsForValue().set("1","1");
        System.out.println(redisTemplate.opsForValue().get("1"));
        redisTemplate.opsForValue().set("2","2",10, TimeUnit.MINUTES);
        redisTemplate.opsForValue().setIfAbsent("1","5");
    }
    @Test
    public void test2(){
        redisTemplate.opsForHash().put("100","5",6);
        System.out.println(redisTemplate.opsForHash().get("100", "5"));
        redisTemplate.opsForHash().keys("100");
        redisTemplate.opsForHash().values("100");
        redisTemplate.opsForHash().delete("100","1");
    }
    @Test
    public void test3() throws Exception{
        CloseableHttpClient httpClient = HttpClients.createDefault();

        HttpGet httpGet = new HttpGet("http://localhost:8080/admin/shop/status");
        httpGet.setHeader("token","eyJhbGciOiJIUzI1NiJ9.eyJlbXBJZCI6MSwiZXhwIjoxNzc0MTQ5NDY0fQ.f9Wcv2REyNvRRrXlZywo-uCWUqWvFldqjqU2AZlzhbk");
        CloseableHttpResponse execute = httpClient.execute(httpGet);
        HttpEntity entity = execute.getEntity();
        int statusCode = execute.getStatusLine().getStatusCode();
        System.out.println("服务器返回状态码为："+statusCode);
        System.out.println(EntityUtils.toString(entity));

        execute.close();
        httpClient.close();
    }
    @Test
    public void test4() throws Exception{
        HttpClient httpClient = HttpClients.createDefault();
        HttpPost httpPost = new HttpPost("http://localhost:8080/admin/employee/login");

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("username","admin");
        jsonObject.put("password","123456");

        StringEntity stringEntity = new StringEntity(jsonObject.toString());
        stringEntity.setContentEncoding("utf-8");
        stringEntity.setContentType("application/json");

        httpPost.setEntity(stringEntity);

        CloseableHttpResponse execute = (CloseableHttpResponse) httpClient.execute(httpPost);

        int statusCode = execute.getStatusLine().getStatusCode();
        HttpEntity entity = execute.getEntity();
        System.out.println(statusCode+EntityUtils.toString(entity));
    }
    @Test
    public void test5() throws Exception{
        XSSFWorkbook xssfWorkbook = new XSSFWorkbook();
        XSSFSheet info = xssfWorkbook.createSheet("info");
        XSSFRow row = info.createRow(0);
        row.createCell(0).setCellValue("姓名");
        row.createCell(1).setCellValue("城市");
        row = info.createRow(1);
        row.createCell(0).setCellValue("张三");
        row.createCell(1).setCellValue("北京");
        xssfWorkbook.write(Files.newOutputStream(Paths.get("F:\\垃圾测试文件\\1.xls")));
        xssfWorkbook.close();
    }


}
