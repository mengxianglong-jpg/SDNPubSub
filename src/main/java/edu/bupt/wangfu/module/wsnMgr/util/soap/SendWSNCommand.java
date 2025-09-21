package edu.bupt.wangfu.module.wsnMgr.util.soap;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.apache.commons.httpclient.HttpClient;
import org.apache.commons.httpclient.methods.PostMethod;
import org.apache.commons.httpclient.methods.StringRequestEntity;
import org.apache.commons.httpclient.params.HttpMethodParams;
import org.apache.commons.httpclient.MultiThreadedHttpConnectionManager;
import org.apache.commons.httpclient.params.HttpParams;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;

import java.io.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import static edu.bupt.wangfu.module.util.Constant.DELAY;
import static edu.bupt.wangfu.module.util.Constant.LOST_RATE;

/**
 * 向wsn发送订阅消息
 */
@Data
@AllArgsConstructor
public class SendWSNCommand {
    private String receiveAddr;
    private String wsnAddr;
    private String endpointAddr;
    private String localServiceAddr;
    private String subscriptionAddr;
    private HttpClient client;
    private static int counter = 0;

    public SendWSNCommand(String receiveAddr, String wsnAddress) {
        localServiceAddr = receiveAddr;
        wsnAddr = wsnAddress;
        endpointAddr = null;
        client = new HttpClient(new MultiThreadedHttpConnectionManager());
    }

    /**
     * 订阅操作，时延和丢包率采用默认值
     * @param id
     * @param topic
     * @return
     */
    public String subscribe(String id, String topic) {
        return subscribe(id, topic, localServiceAddr, Long.parseLong(DELAY), Double.parseDouble(LOST_RATE));
    }

    /**
     * 订阅相关主题
     *
     * @param topic
     * @return
     */
    public String subscribe(String id, String topic, String receiveAddress, long delay, double lostRate) {
        String content = "";
        String returnValue = "";

        content += "<?xml version=\"1.0\" encoding=\"UTF-8\"?>";
        content += "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:org=\"http://edu.bupt.wangfu.module.wsnMgr.util.soap\">";
        content += "<soapenv:Header/>";
        content += "<soapenv:Body>";
        content += "<org:WsnProcess>";
        content  +=  EscapeSequenceGenerate(
                "<wsnt:Subscribe xmlns:wsnt=\"http://docs.oasis-open.org/wsnMgr/b-2\" xmlns:wsa=\"http://www.w3.org/2005/08/addressing\">");
        content += EscapeSequenceGenerate("<wsnt:ConsumerReference>");
        content += EscapeSequenceGenerate(" <wsa:Address>");
        content += EscapeSequenceGenerate("<id>" + id + "</id>");
        content += EscapeSequenceGenerate("<topic>" + topic + "</topic>");
        content += EscapeSequenceGenerate("<userAddress>" + receiveAddress + "</userAddress>");
        content += EscapeSequenceGenerate("<delay>" + delay + "</delay>");
        content += EscapeSequenceGenerate("<lostRate>" + lostRate + "</lostRate>");
        content += EscapeSequenceGenerate("</wsa:Address>");
        content += EscapeSequenceGenerate("</wsnt:ConsumerReference>");
        content += EscapeSequenceGenerate("<wsnt:Filter>");
        content += EscapeSequenceGenerate("<wsnt:TopicExpression Dialect=\"http://docs.oasis-open.org/wsn/t-1/TopicExpression/Simple\">");
        content += EscapeSequenceGenerate(topic);
        content += EscapeSequenceGenerate("</wsnt:TopicExpression>");
        content += EscapeSequenceGenerate("</wsnt:Filter>");
        content += EscapeSequenceGenerate("<wsnt:SubscriberAddress>");
        content += EscapeSequenceGenerate("</wsnt:SubscriberAddress>");
        content += EscapeSequenceGenerate("</wsnt:Subscribe>");
        content += "</org:WsnProcess>";
        content += "</soapenv:Body>";
        content += "</soapenv:Envelope>";
        //System.out.println("delay=== "+delay);
        String[] responseValue = send(wsnAddr + "/wsnprocess/",new HashMap<String,String>(), "utf-8", true, content.trim());

        //System.out.println("returnValue= "+returnValue);
        if(responseValue[0].equals("200") && !responseValue[1].contains("failed")) {
            returnValue="ok";
            //System.out.println("returnValue= "+returnValue);
            SubscribeResponse response = new SubscribeResponse();
            String message = responseValue[1];
            int messageStart = message.indexOf("<ns2:Address>") + 13;
            int messageEnd = message.indexOf("</ns2:Address>");
            if( ( messageStart >= 0 ) && ( messageEnd >= 0 ) )
            {
                String address = message.substring(messageStart, messageEnd);
                subscriptionAddr = address;
                System.out.println("******************************subscribe Address " + subscriptionAddr);
            }
        } else {
            returnValue="error";
        }
        return returnValue;
    }

    /**
     * 将<、>切换为xml格式
     *
     * @param string
     * @return
     */
    public static String EscapeSequenceGenerate(String string){
        string = string.replaceAll("<", "&lt;");
        string = string.replaceAll(">", "&gt;");
        return string;
    }

    protected String[] send(String url, Map<String, String> params, String charset, boolean pretty, String content){

        int statusCode = 0;
        String res = null;
        try (CloseableHttpClient client= HttpClients.createDefault()) {
            //1.创建httpclient对象

            //2.创建post对象
            HttpPost post=new HttpPost(url);
            post.addHeader("Content-Type","text/xml");
//            post.addHeader("CharsetName","UTF-8");
            post.setEntity(new StringEntity(content, StandardCharsets.UTF_8));

            //3.执行post方法:得到结果
            CloseableHttpResponse response = client.execute(post);
            //4.处理结果
            //1.得到状态码
            statusCode = response.getStatusLine().getStatusCode();
            System.out.println(statusCode);
            //2.得到实体内容
            HttpEntity entity = response.getEntity();
            String resp = EntityUtils.toString(entity, "utf-8");
            System.out.println("resp: " + resp);

            // 解析结果
            StringBuffer responseBuffer = new StringBuffer();
            InputStream is = new ByteArrayInputStream( resp.getBytes( charset ) );
            InputStreamReader isReader = new InputStreamReader(is);
            BufferedReader reader = new BufferedReader(isReader);
            String line;
            System.out.println("----------1");
            while ((line = reader.readLine()) != null) {
                System.out.println("----------2");
                if (pretty)
                    responseBuffer.append(line).append(System.getProperty("line.separator"));
                else
                    responseBuffer.append(line);
            }
            System.out.println("----------3");
            reader.close();
            System.out.println("----------4");
            res = responseBuffer.toString();
            res = res.replaceAll("&lt;", "<");
            res = res.replaceAll("&gt;", ">");
            res = res.replaceAll("&quot;", "\"\"");
            System.out.println("res:  "+res);
            client.close();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            //5.关闭连接
        }

        return new String[] {String.valueOf(statusCode), res};
    }
    protected String[] send2(String url, Map<String, String> params, String charset, boolean pretty, String content) {
        StringBuffer response = new StringBuffer();
//        HttpClient client = new HttpClient();
        PostMethod method = new PostMethod(url);
        method.setQueryString("");
        try {
            content = new String(content.getBytes("UTF-8"),"ISO-8859-1");
        } catch (UnsupportedEncodingException e1) {
            e1.printStackTrace();
        }
//		method.setRequestBody(content);
        System.out.println("content:   "+content);
        try {
            method.setRequestEntity(new StringRequestEntity(content, "text/xml", "utf-8"));
            System.out.println("method.setRequestEntity");
        } catch (UnsupportedEncodingException e1) {
            // TODO Auto-generated catch block
            e1.printStackTrace();
        }
        if (params != null) {
            HttpMethodParams p = new HttpMethodParams();

            for (Map.Entry<String, String> entry : params.entrySet()) {
                p.setParameter(entry.getKey(), entry.getValue());
            }
            method.setParams(p);
            System.out.println("method.setParams(p)");
        }
        try {
            int status = client.executeMethod(method);
            System.out.println("client.executeMethod  === status:"+status);
            counter++;
            System.out.println("isresponsecounter11:"+counter);
            System.out.println("----------5");
            BufferedReader reader = new BufferedReader(new InputStreamReader(method.getResponseBodyAsStream(), charset));
            String line;
            System.out.println("----------1");
            while ((line = reader.readLine()) != null) {
                System.out.println("----------2");
                if (pretty)
                    response.append(line).append(System.getProperty("line.separator"));
                else
                    response.append(line);
            }
            System.out.println("----------3");
            reader.close();
            method.releaseConnection();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            method.releaseConnection();
        }
        System.out.println("----------4");
        String res = response.toString();
        res = res.replaceAll("&lt;", "<");
        res = res.replaceAll("&gt;", ">");
        res = res.replaceAll("&quot;", "\"\"");
        System.out.println("response:  "+res);
        return new String[] {String.valueOf(method.getStatusCode()),res};
    }
}
