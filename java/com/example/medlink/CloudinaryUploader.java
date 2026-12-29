package com.example.medlink;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Direct unsigned uploads only. Never place a Cloudinary API secret in this app. */
public final class CloudinaryUploader {
    // Cloudinary cloud name and unsigned upload preset
    private static final String CLOUD_NAME = "YOUR_CLOUD_NAME";
    private static final String UPLOAD_PRESET = "YOUR_UNSIGNED_UPLOAD_PRESET";

    // Single background thread for file uploads
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();

    // Callback returns upload result or error
    public interface Callback { void onSuccess(String secureUrl, String publicId, String fileName, String mimeType, long size); void onError(String message); }

    // Prevent creating instances of this utility class
    private CloudinaryUploader() { }

    public static void upload(Context context, Uri uri, String folder, Callback callback) {
        // Run upload in background so the UI thread is not blocked
        EXECUTOR.execute(() -> {
            try {
                // Get file information from the selected Url
                ContentResolver resolver=context.getContentResolver(); String fileName=fileName(resolver,uri); String mime=resolver.getType(uri); long size=size(resolver,uri);

                // Create a unique multipart boundary for the HTTP request
                String boundary="----MedLink"+ UUID.randomUUID();

                // Create Cloudinary unsigned upload connection
                HttpURLConnection c=(HttpURLConnection)new URL("https://api.cloudinary.com/v1_1/"+CLOUD_NAME+"/auto/upload").openConnection();
                c.setDoOutput(true);c.setRequestMethod("POST");c.setRequestProperty("Content-Type","multipart/form-data; boundary="+boundary);

                // Send upload preset, folder and file data to Cloudinary
                try(DataOutputStream out=new DataOutputStream(c.getOutputStream());InputStream in=resolver.openInputStream(uri)){
                    field(out,boundary,"upload_preset",UPLOAD_PRESET);
                    field(out,boundary,"folder",folder);

                    // Add the selected file to the multipart request
                    out.writeBytes("--"+boundary+"\r\nContent-Disposition: form-data; name=\"file\"; filename=\""+fileName.replace("\"","")+"\"\r\nContent-Type: "+(mime==null?"application/octet-stream":mime)+"\r\n\r\n");

                    // Copy file data to the HTTP request
                    byte[] buffer=new byte[8192];int n;while((n=in.read(buffer))!=-1)out.write(buffer,0,n);

                    // Finish the multipart request
                    out.writeBytes("\r\n--"+boundary+"--\r\n");
                }

                // Read Cloudinary response
                int code=c.getResponseCode();InputStream response=code>=200&&code<300?c.getInputStream():c.getErrorStream();String json=read(response);

                // Stop if Cloudinary returned an error
                if(code<200||code>=300)throw new Exception("Cloudinary upload failed (HTTP "+code+"): "+json);

                // Get uploaded file URL and public ID from the response
                String secure=jsonValue(json,"secure_url"), publicId=jsonValue(json,"public_id");

                // Make sure Cloudinary returned a usable secure URL
                if(secure==null)throw new Exception("Cloudinary did not return a secure URL.");

                // Return successful upload information to the caller
                callback.onSuccess(secure,publicId,fileName,mime==null?"application/octet-stream":mime,size);
            }catch(Exception e){
                // Return upload error to the caller
                callback.onError(e.getMessage()==null?"Cloudinary upload failed.":e.getMessage());
            }
        });
    }

    // Add a text field to the multipart HTTP request
    private static void field(DataOutputStream o,String b,String n,String v)throws Exception{o.writeBytes("--"+b+"\r\nContent-Disposition: form-data; name=\""+n+"\"\r\n\r\n"+v+"\r\n");}

    // Read the HTTP response into a single String
    private static String read(InputStream in)throws Exception{if(in==null)return "";BufferedReader r=new BufferedReader(new InputStreamReader(in));StringBuilder b=new StringBuilder();String s;while((s=r.readLine())!=null)b.append(s);return b.toString();}

    // Extract a value from Cloudinary's JSON response
    private static String jsonValue(String json,String key){String marker="\""+key+"\":\"";int start=json.indexOf(marker);if(start<0)return null;start+=marker.length();int end=json.indexOf('"',start);return end<0?null:json.substring(start,end).replace("\\/","/");}

    // Get the original file name from the selected Uri
    private static String fileName(ContentResolver r,Uri u){try(Cursor c=r.query(u,null,null,null,null)){if(c!=null&&c.moveToFirst()){int i=c.getColumnIndex(OpenableColumns.DISPLAY_NAME);if(i>=0)return c.getString(i);}}return "upload";}

    // Get the original file size from the selected Uri
    private static long size(ContentResolver r,Uri u){try(Cursor c=r.query(u,null,null,null,null)){if(c!=null&&c.moveToFirst()){int i=c.getColumnIndex(OpenableColumns.SIZE);if(i>=0)return c.getLong(i);}}return -1;}
}

