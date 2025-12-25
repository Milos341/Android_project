package milos.markovic;


import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class HttpHelper {
    private static final int SUCCESS = 200;

    // HTTP get jsonArray
    // salje GET zahtev na URL koji joj posaljemo
    // kao odgovor ocekuje niz JSON objekata
    public JSONArray getJSONArrayFromURL(String urlString) throws IOException, JSONException {
        HttpURLConnection urlConnection = null;
        java.net.URL url = new URL(urlString);
        urlConnection = (HttpURLConnection) url.openConnection();
        //urlConnection = (HttpURLConnection) url.openConnection(java.net.Proxy.NO_PROXY);


        // header fields
        urlConnection.setRequestMethod("GET");
        urlConnection.setRequestProperty("Accept", "application/json");
        urlConnection.setReadTimeout(10000 /* milliseconds */);
        urlConnection.setConnectTimeout(15000 /* milliseconds */);
//        try{
//            urlConnection.connect();
//            Log.d("HTTP GET", "Response code: " + urlConnection.getResponseCode());
//            Log.d("HTTP GET", "Response message: " + urlConnection.getResponseMessage());
//        }catch (IOException e){
//            Log.e("HTTP GET", "Connection error: " + e.getMessage(), e);
//            return null;
//        }

        // citamo sta je server poslao
        BufferedReader br = new BufferedReader(new InputStreamReader(url.openStream()));
        //BufferedReader br = new BufferedReader(new InputStreamReader(urlConnection.getInputStream()));

        StringBuilder sb = new StringBuilder();
        String line;
        while((line = br.readLine()) != null){
            sb.append(line + "\n");
        }
        br.close();

        String jsonString = sb.toString();
        Log.d("HTTP GET", "JSON data- " + jsonString);
        int responseCode = urlConnection.getResponseCode();
        urlConnection.disconnect();

        // citamo odgovor i saljemo ga kao JSON objekat ili null ako je doslo do greske
        return responseCode == SUCCESS ? new JSONArray(jsonString) : null;
    }

    // HTTP get json object
    public JSONObject getJSONObjectFromURL(String urlString) throws IOException, JSONException{
        HttpURLConnection urlConnection = null;
        java.net.URL url = new URL(urlString);
        urlConnection = (HttpURLConnection) url.openConnection();
        // header fields
        urlConnection.setRequestMethod("GET");
        urlConnection.setRequestProperty("Accept", "application/json");
        urlConnection.setReadTimeout(10000 /* milliseconds */);
        urlConnection.setConnectTimeout(15000 /* milliseconds */);
        try{
            urlConnection.connect();
        }catch (IOException e){
            return null;
        }

        // citamo odgovor koji je server poslao
        BufferedReader br = new BufferedReader(new InputStreamReader(url.openStream()));
        StringBuilder sb = new StringBuilder();
        String line;
        while((line = br.readLine()) != null){
            sb.append(line + "\n");
        }
        br.close();

        String jsonString = sb.toString();
        Log.d("HTTP GET", "JSON obj- " + jsonString);
        int responseCode = urlConnection.getResponseCode();
        urlConnection.disconnect();

        return responseCode == SUCCESS ? new JSONObject(jsonString) : null;
    }

    // vraca JSON objekat
    public JSONObject postJSONObjectFromURL(String urlString, JSONObject jsonObject) throws IOException, JSONException{
        HttpURLConnection urlConnection = null;
        java.net.URL url = new URL(urlString);
        urlConnection = (HttpURLConnection) url.openConnection();
        urlConnection.setRequestMethod("POST");
        urlConnection.setRequestProperty("Content-Type", "application/json;charset=UTF-8");
        urlConnection.setRequestProperty("Accept", "application/json");
        // needed when used POST or PUT methods
        urlConnection.setDoOutput(true);
        urlConnection.setDoInput(true);
        urlConnection.setReadTimeout(10000);
        urlConnection.setConnectTimeout(15000);
        try{
            urlConnection.connect();
        }catch (IOException e){
            return null;
        }

        // slanje podataka u tijelu zahjeva
        DataOutputStream os = new DataOutputStream(urlConnection.getOutputStream());
        // write json object
        os.writeBytes(jsonObject.toString());
        os.flush();
        os.close();

        int responseCode = urlConnection.getResponseCode();
        Log.i("STATUS", String.valueOf(urlConnection.getResponseCode()));
        Log.i("MSG", urlConnection.getResponseMessage());

        // citanje odgovora sa servera
        if (responseCode == SUCCESS) {
            BufferedReader br = new BufferedReader(new InputStreamReader(urlConnection.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line + "\n");
            }
            br.close();
            String jsonString = sb.toString();
            Log.d("HTTP POST", "JSON response: " + jsonString);
            urlConnection.disconnect();
            return new JSONObject(jsonString);
        } else {
            Log.e("HTTP POST", "Error response code: " + responseCode);
            urlConnection.disconnect();
            return null;
        }
    }

    public boolean httpDelete(String urlString) throws IOException, JSONException{
        HttpURLConnection urlConnection = null;
        java.net.URL url = new URL(urlString);
        urlConnection = (HttpURLConnection) url.openConnection();
        urlConnection.setRequestMethod("DELETE");
        urlConnection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        urlConnection.setRequestProperty("Accept", "application/json");
        urlConnection.setReadTimeout(10000);
        urlConnection.setConnectTimeout(15000);
        try{
            urlConnection.connect();
        }catch (IOException e){
            return false;
        }

        int responseCode = urlConnection.getResponseCode();

        Log.i("STATUS", String.valueOf(responseCode));
        Log.i("MSG", urlConnection.getResponseMessage());
        urlConnection.disconnect();

        return (responseCode == SUCCESS);
    }

    public JSONObject postJSONObjectToURL(String urlString, JSONObject jsonObject) throws IOException, org.json.JSONException{
        HttpURLConnection urlConnection = null;
        java.net.URL url = new URL(urlString);
        urlConnection = (HttpURLConnection) url.openConnection();
        urlConnection.setRequestMethod("POST");
        urlConnection.setRequestProperty("Content-Type", "application/json;charset=UTF-8");
        urlConnection.setRequestProperty("Accept", "application/json");
        // needed when used POST or PUT methods
        urlConnection.setDoOutput(true);
        urlConnection.setDoInput(true);
        urlConnection.setReadTimeout(10000);
        urlConnection.setConnectTimeout(15000);
        try{
            urlConnection.connect();
        }catch (IOException e){
            return null;
        }

        // slanje podataka u tijelu zahjeva
        DataOutputStream os = new DataOutputStream(urlConnection.getOutputStream());
        // write json object
        os.writeBytes(jsonObject.toString());
        os.flush();
        os.close();

        int responseCode = urlConnection.getResponseCode();
        Log.i("STATUS", String.valueOf(urlConnection.getResponseCode()));
        Log.i("MSG", urlConnection.getResponseMessage());

        // citanje odgovora sa servera
        if (responseCode == SUCCESS) {
            BufferedReader br = new BufferedReader(new InputStreamReader(urlConnection.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line + "\n");
            }
            br.close();
            String jsonString = sb.toString();
            Log.d("HTTP POST", "JSON response: " + jsonString);
            urlConnection.disconnect();
            return new JSONObject(jsonString);
        } else {
            Log.e("HTTP POST", "Error response code: " + responseCode);
            urlConnection.disconnect();
            return null;
        }
    }
}
