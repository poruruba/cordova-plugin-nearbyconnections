package jp.or.sample.plugin.NearByConnections;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.util.Log;
import org.apache.cordova.CordovaInterface;
import org.apache.cordova.CordovaPlugin;
import org.apache.cordova.CallbackContext;
import org.apache.cordova.CordovaWebView;
import org.apache.cordova.PluginResult;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import com.google.android.gms.nearby.connection.AdvertisingOptions;
import com.google.android.gms.nearby.connection.ConnectionsClient;
import com.google.android.gms.nearby.Nearby;
import com.google.android.gms.nearby.connection.Strategy;
import com.google.android.gms.nearby.connection.DiscoveryOptions;
import com.google.android.gms.nearby.connection.ConnectionResolution;
import com.google.android.gms.nearby.connection.ConnectionsStatusCodes;
import com.google.android.gms.nearby.connection.EndpointDiscoveryCallback;
import com.google.android.gms.nearby.connection.DiscoveredEndpointInfo;
import com.google.android.gms.nearby.connection.Payload;
import com.google.android.gms.nearby.connection.PayloadCallback;
import com.google.android.gms.nearby.connection.PayloadTransferUpdate;
import com.google.android.gms.nearby.connection.ConnectionInfo;
import com.google.android.gms.nearby.connection.ConnectionLifecycleCallback;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.Base64;
import java.util.HashSet;
import java.util.Set;

public class Main extends CordovaPlugin {
    public static String TAG = "NearByConnectionsPlugin.Main";
    private Activity activity;
    private CallbackContext callback;
    private CallbackContext returnCallback;
    String userUuid;
    String nowRole;
    Set<String> discoveredEndpointId;
    String targetEndpointId;

    ConnectionsClient client;

    @Override
    public void initialize(CordovaInterface cordova, CordovaWebView webView) {
        Log.d(TAG, "[Plugin] initialize called");
        super.initialize(cordova, webView);

        discoveredEndpointId = new HashSet<>();
        activity = cordova.getActivity();
        client = Nearby.getConnectionsClient(activity);
    }

    @Override
    public void onResume(boolean multitasking) {
        Log.d(TAG, "[Plugin] onResume called");
        super.onResume(multitasking);
    }

    @Override
    public void onPause(boolean multitasking) {
        Log.d(TAG, "[Plugin] onPause called");
        super.onPause(multitasking);
    }

    @Override
    public void onNewIntent(Intent intent) {
        Log.d(TAG, "[Plugin] onNewIntent called");
        super.onNewIntent(intent);
    }

    void sendMessageToJs(JSONObject message) {
        if (callback != null) {
            final PluginResult result = new PluginResult(PluginResult.Status.OK, message);
            result.setKeepCallback(true);
            callback.sendPluginResult(result);
        }
    }

    @Override
    public boolean execute(String action, JSONArray args, final CallbackContext callbackContext) throws JSONException {
        Log.d(TAG, "[Plugin] execute " + action + " called");
        if (action.equals("startAdvertising")) {
            if (args.length() < 3) {
                callbackContext.error("invalid params");
                return false;
            }

            if( nowRole != null ){
                callbackContext.error("invalid state");
                return false;
            }

            try {
                String arg0 = args.getString(0);
                String serviceId = args.getString(1);
                String userUuid = args.getString(2);

                Strategy strategy;
                if (arg0.equals("P2P_STAR"))
                    strategy = Strategy.P2P_STAR;
                else if (arg0.equals("P2P_CLUSTER"))
                    strategy = Strategy.P2P_CLUSTER;
                else if (arg0.equals("P2P_POINT_TO_POINT"))
                    strategy = Strategy.P2P_POINT_TO_POINT;
                else {
                    callbackContext.error("Invalid param");
                    return false;
                }

                startAdvertising(strategy, serviceId, userUuid);
                callbackContext.success("OK");
            }catch (Exception ex){
                callbackContext.error(ex.getMessage());
            }
        }else

        if (action.equals("stopAdvertising")){
            if( nowRole != null && !nowRole.equals("advertising")){
                callbackContext.error("invalid state");
                return false;
            }

            stopAdvertising();
            callbackContext.success("OK");
        }else

        if (action.equals("disconnectAdvertising")){
            if( nowRole != null && !nowRole.equals("advertising")){
                callbackContext.error("invalid state");
                return false;
            }

            disconnectAdvertising();
            callbackContext.success("OK");
        }else

        if (action.equals("disconnectFromEndpoint")){
            if (args.length() < 1) {
                callbackContext.error("invalid params");
                return false;
            }

            if( !nowRole.equals("advertising")){
                callbackContext.error("invalid state");
                return false;
            }

            try{
                String arg0 = args.getString(0);

                disconnectFromEndpoint(arg0);
                callbackContext.success("OK");
            }catch (Exception ex){
                callbackContext.error(ex.getMessage());
            }
        }else

        if (action.equals("startDiscovery")) {
            if (args.length() < 3) {
                callbackContext.error("invalid params");
                return false;
            }

            if( nowRole != null ){
                callbackContext.error("invalid state");
                return false;
            }

            try{
                String stragegy = args.getString(0);
                String serviceId = args.getString(1);
                String userUuid = args.getString(2);

                Strategy discoveryStrategy;
                if( stragegy.equals("P2P_STAR") )
                    discoveryStrategy = Strategy.P2P_STAR;
                else if(stragegy.equals("P2P_CLUSTER") )
                    discoveryStrategy = Strategy.P2P_CLUSTER;
                else if(stragegy.equals("P2P_POINT_TO_POINT"))
                    discoveryStrategy = Strategy.P2P_POINT_TO_POINT;
                else{
                    callbackContext.error("Invalid param");
                    return false;
                }

                startDiscovery(discoveryStrategy, serviceId, userUuid);
                callbackContext.success("OK");
            }catch (Exception ex){
                callbackContext.error(ex.getMessage());
            }
        } else

        if (action.equals("stopDiscovery")) {
            if( nowRole != null && !nowRole.equals("discovery")){
                callbackContext.error("invalid state");
                return false;
            }

            stopDiscovery();
            callbackContext.success("OK");
        } else

        if (action.equals("disconnectDiscovery")) {
            if( nowRole != null && !nowRole.equals("discovery")){
                callbackContext.error("invalid state");
                return false;
            }

            disconnectDiscovery();
            callbackContext.success("OK");
        } else

        if (action.equals("sendRequest")) {
            if (args.length() < 2) {
                callbackContext.error("invalid params");
                return false;
            }

            if( !nowRole.equals("advertising")){
                callbackContext.error("invalid state");
                return false;
            }

            try{
                String endpointId = args.getString(0);
                String message = args.getString(1);
                boolean isBase64Encode = false;
                if( args.length() >= 2  && !args.isNull(2))
                    isBase64Encode = args.getBoolean(2);

                returnCallback = callbackContext;
                if( !isBase64Encode )
                    sendRequest(endpointId, message);
                else
                    sendRequestFile(endpointId, message);
            }catch(Exception ex){
                callbackContext.error(ex.getMessage());
            }
        } else

        if (action.equals("sendRequestAll")) {
            if (args.length() < 1) {
                callbackContext.error("invalid params");
                return false;
            }

            if( !nowRole.equals("advertising")){
                callbackContext.error("invalid state");
                return false;
            }

            try{
                String arg0 = args.getString(0);
                boolean isBase64Encode = false;
                if( args.length() >= 1 && !args.isNull(1))
                    isBase64Encode = args.getBoolean(1);

                if( !isBase64Encode )
                    sendRequestAll(arg0);
                else
                    sendRequestFileAll(arg0);
                callbackContext.success("OK");
            }catch(Exception ex){
                callbackContext.error(ex.getMessage());
            }
        } else

        if (action.equals("sendResponse")) {
            if (args.length() < 1) {
                callbackContext.error("invalid params");
                return false;
            }

            if( !nowRole.equals("discovery")){
                callbackContext.error("invalid state");
                return false;
            }

            try{
                String arg0 = args.getString(0);
                boolean isBase64Encode = false;
                if( args.length() >= 1  && !args.isNull(1))
                    isBase64Encode = args.getBoolean(1);

                returnCallback = callbackContext;
                if( !isBase64Encode)
                    sendResponse(arg0);
                else
                    sendResponseFile(arg0);
            }catch(Exception ex){
                callbackContext.error(ex.getMessage());
            }
        } else

        if (action.equals("setCallback")) {
            if (args.length() < 1) {
                callbackContext.error("invalid params");
                return false;
            }

            try{
                boolean arg0 = args.getBoolean(0);
                if( arg0 ){
                    callback = callbackContext;
                }else{
                    callback = null;
                    callbackContext.success("OK");
                }
            }catch(Exception ex){
                callbackContext.error(ex.getMessage());
            }
        } else

        {
            String message = "Unknown action : (" + action + ") " + args.getString(0);
            Log.d(TAG, message);
            callbackContext.error(message);
            return false;
        }

        return true;
    }

    void startDiscovery(Strategy strategy, String serviceId, String userUuid) throws Exception {
        Log.d(TAG, "startDiscovery called");

        this.userUuid = userUuid;
        nowRole = "discovery";
        DiscoveryOptions discoveryOptions = new DiscoveryOptions.Builder().setStrategy(strategy).build();
        client
                .startDiscovery(serviceId, endpointDiscoveryCallback, discoveryOptions)
                .addOnSuccessListener(
                        (Void unused) -> {
                            Log.d(TAG, "getConnectionsClient SuccessListener");
                            if( callback != null ){
                                try {
                                    JSONObject json = new JSONObject();
                                    json.put("module", "startDiscovery");
                                    json.put("serviceId", serviceId);
                                    json.put("callback", "OnSuccess");
                                    sendMessageToJs(json);
                                }catch(Exception ex){
                                    Log.e(TAG, ex.getMessage());
                                }
                            }
                        })
                .addOnFailureListener(
                        (Exception e) -> {
                            Log.d(TAG, "getConnectionsClient FailureListener: " + e.getMessage());
                            if( callback != null ){
                                try {
                                    JSONObject json = new JSONObject();
                                    json.put("module", "startDiscovery");
                                    json.put("serviceId", serviceId);
                                    json.put("callback", "OnFailure");
                                    json.put("message", e.getMessage());
                                    sendMessageToJs(json);
                                }catch(Exception ex){
                                    Log.e(TAG, ex.getMessage());
                                }
                            }
                        });
    }

    final EndpointDiscoveryCallback endpointDiscoveryCallback = new EndpointDiscoveryCallback() {
        @Override
        public void onEndpointFound(String endpointId, DiscoveredEndpointInfo info) {
            Log.d(TAG, "onEndpointFound endpointId=" + endpointId);
            client
                    .requestConnection(userUuid, endpointId, discoveryLifecycleCallback)
                    .addOnSuccessListener(
                            (Void unused) -> {
                                Log.d(TAG, "EndpointDiscovery requestConnection OnSuccessListener");
                                try {
                                    JSONObject json = new JSONObject();
                                    json.put("module", "requestConnection");
                                    json.put("endpointId", endpointId);
                                    json.put("endpointName", info.getEndpointName());
                                    json.put("serviceId", info.getServiceId());
                                    json.put("callback", "OnSuccess");
                                    sendMessageToJs(json);
                                }catch(Exception ex){
                                    Log.e(TAG, ex.getMessage());
                                }
                            })
                    .addOnFailureListener(
                            (Exception e) -> {
                                Log.d(TAG, "EndpointDiscovery requestConnection OnFailureListener: " + e.getMessage());
                                try {
                                    JSONObject json = new JSONObject();
                                    json.put("module", "requestConnection");
                                    json.put("endpointId", endpointId);
                                    json.put("endpointName", info.getEndpointName());
                                    json.put("serviceId", info.getServiceId());
                                    json.put("callback", "OnFailure");
                                    json.put("message", e.getMessage());
                                    sendMessageToJs(json);
                                }catch(Exception ex){
                                    Log.e(TAG, ex.getMessage());
                                }
                            });
        }

        @Override
        public void onEndpointLost(String endpointId) {
            Log.d(TAG, "EndpointDiscovery onEndpointLost");
            try {
                JSONObject json = new JSONObject();
                json.put("type", "OnEndpointLost");
                json.put("endpointId", endpointId);
                sendMessageToJs(json);
            }catch(Exception ex){
                Log.e(TAG, ex.getMessage());
            }
        }
    };

    final PayloadCallback listener = new PayloadCallback() {
        @Override
        public void onPayloadReceived(String endpointId, Payload payload) {
            Log.d(TAG, "PayloadCallback.onPayloadReceived endpointId=" + endpointId + "(" + payload.getType() + ")");
            int type = payload.getType();
            if (type == Payload.Type.BYTES) {
                try {
                    byte[] receivedBytes = payload.asBytes();
                    JSONObject json = new JSONObject();
                    json.put("module", "PayloadCallback");
                    json.put("callback", "onPayloadReceived");
                    json.put("endpointId", endpointId);
                    json.put("type", "BYTES");
                    json.put("payload", new String(receivedBytes));
                    sendMessageToJs(json);
                } catch (Exception ex) {
                    Log.e(TAG, ex.getMessage());
                }
            }else if( type == Payload.Type.FILE ){
                Uri uri = payload.asFile().asUri();
                try {
                    InputStream input = activity.getContentResolver().openInputStream(uri);
                    ByteArrayOutputStream bos = new ByteArrayOutputStream();
                    byte[] buffer = new byte[1024];
                    int length;
                    while((length = input.read(buffer)) != -1) {
                        bos.write(buffer, 0, length);
                    }

                    byte[] receivedBytes = bos.toByteArray();
                    bos.close();
                    JSONObject json = new JSONObject();
                    json.put("module", "PayloadCallback");
                    json.put("callback", "onPayloadReceived");
                    json.put("endpointId", endpointId);
                    json.put("type", "FILE");
                    String encoded = Base64.getEncoder().encodeToString(receivedBytes);
                    json.put("payload", encoded);

                    sendMessageToJs(json);
                }catch(Exception ex){
                    Log.e(TAG, ex.getMessage());
                }
            } else {
                Log.e(TAG, "Unsupported Payload.Type");
            }
        }

        @Override
        public void onPayloadTransferUpdate(String endpointId, PayloadTransferUpdate update) {
//            Log.d(TAG, "PayloadCallback.onPayloadTransferUpdate endpointId=" + endpointId);
        }
    };

    final ConnectionLifecycleCallback discoveryLifecycleCallback =
            new ConnectionLifecycleCallback() {
                @Override
                public void onConnectionInitiated(String endpointId, ConnectionInfo connectionInfo) {
                    Log.d(TAG, "discoveryLifecycleCallback.onConnectionInitiated (" + connectionInfo.getEndpointName() + ":" + endpointId + ")");
                    client.acceptConnection(endpointId, listener);
                    try {
                        JSONObject json = new JSONObject();
                        json.put("module", "LifecycleCallback");
                        json.put("callback", "onConnectionInitiated");
                        json.put("endpointId", endpointId);
                        json.put("endpointName", connectionInfo.getEndpointName());
                        sendMessageToJs(json);
                    }catch(Exception ex){
                        Log.e(TAG, ex.getMessage());
                    }
                }

                @Override
                public void onConnectionResult(String endpointId, ConnectionResolution result) {
                    Log.d(TAG, "discoveryLifecycleCallback.onConnectionResult(" + result.getStatus().getStatusCode() + ") endpointId=" + endpointId);
                    try {
                        JSONObject json = new JSONObject();
                        json.put("module", "LifecycleCallback");
                        json.put("callback", "onConnectionResult");
                        json.put("endpointId", endpointId);
                        switch(result.getStatus().getStatusCode()){
                            case ConnectionsStatusCodes.STATUS_OK: {
                                targetEndpointId = endpointId;
                                json.put("statusCode", "STATUS_OK");
                                break;
                            }
                            case ConnectionsStatusCodes.STATUS_CONNECTION_REJECTED: json.put("statusCode", "STATUS_CONNECTION_REJECTED"); break;
                            case ConnectionsStatusCodes.STATUS_ERROR: json.put("statusCode", "STATUS_ERROR"); break;
                            default: json.put("statusCode", "STATUS_UNKNOWN"); break;
                        }
                        sendMessageToJs(json);
                    }catch(Exception ex){
                        Log.e(TAG, ex.getMessage());
                    }
                }

                @Override
                public void onDisconnected(String endpointId) {
                    Log.d(TAG, "discoveryLifecycleCallback.onDisconnected (" + endpointId + ")");
                    try {
                        JSONObject json = new JSONObject();
                        json.put("module", "LifecycleCallback");
                        json.put("callback", "onDisconnected");
                        json.put("endpointId", endpointId);
                        sendMessageToJs(json);
                    }catch(Exception ex){
                        Log.e(TAG, ex.getMessage());
                    }
                }
            };

    private File createTempFile(byte[] bytes) throws Exception{
        File tempFile = File.createTempFile("temp", null, activity.getCacheDir());
        FileOutputStream fos = new FileOutputStream(tempFile);
        fos.write(bytes);
    	fos.flush();
        fos.close();

        return tempFile;
    }

    void sendRequestFileAll(String message) throws Exception {
        byte[] decodedBytes = Base64.getDecoder().decode(message);

        File tempFile = createTempFile(decodedBytes);
        ParcelFileDescriptor pfd = ParcelFileDescriptor.open(tempFile, ParcelFileDescriptor.MODE_READ_ONLY);
        Payload payload = Payload.fromFile(pfd);

        sendRequestAll(payload);
    }

    void sendRequestAll(String message) throws Exception{
        sendRequestAll(Payload.fromBytes(message.getBytes()));
    }

    void sendRequestAll(Payload payload) throws Exception{
        for (String endpointId : discoveredEndpointId) {
            try {
                client.sendPayload(endpointId, payload)
                        .addOnSuccessListener(
                                (Void unused) -> {
                                    Log.d(TAG, "sendRequest OnSuccessListener");
                                    try {
                                        JSONObject json = new JSONObject();
                                        json.put("module", "sendRequest");
                                        json.put("callback", "OnSuccess");
                                        json.put("endpointId", endpointId);
                                        sendMessageToJs(json);
                                    } catch (Exception ex) {
                                        Log.e(TAG, ex.getMessage());
                                    }
                                })
                        .addOnFailureListener(
                                (Exception e) -> {
                                    Log.d(TAG, "sendRequest OnFailureListener: " + e.getMessage());
                                    try {
                                        JSONObject json = new JSONObject();
                                        json.put("module", "sendRequest");
                                        json.put("callback", "OnFailure");
                                        json.put("endpointId", endpointId);
                                        json.put("message", e.getMessage());
                                        sendMessageToJs(json);
                                    } catch (Exception ex) {
                                        Log.e(TAG, ex.getMessage());
                                    }
                                });
            }catch(Exception ex){
                Log.e(TAG, "sendRequest Failed");
            }
        }
    }

    void sendRequest(String endpointId, String message) throws Exception{
        sendRequest(endpointId, Payload.fromBytes(message.getBytes()));
    }

    void sendRequestFile(String endpointId, String message) throws Exception{
        byte[] decodedBytes = Base64.getDecoder().decode(message);

        File tempFile = createTempFile(decodedBytes);
        ParcelFileDescriptor pfd = ParcelFileDescriptor.open(tempFile, ParcelFileDescriptor.MODE_READ_ONLY);
        Payload payload = Payload.fromFile(pfd);

        sendRequest(endpointId, payload);
    }

    private void sendRequest(String endpointId, Payload payload) throws Exception{
        client.sendPayload(endpointId, payload)
                .addOnSuccessListener(
                        (Void unused) -> {
                            Log.d(TAG, "sendRequest OnSuccessListener");
                            if( returnCallback != null ){
                                returnCallback.success("OK");
                                returnCallback = null;
                            }
                        })
                .addOnFailureListener(
                        (Exception e) -> {
                            Log.d(TAG, "sendRequest OnFailureListener: " + e.getMessage());
                            if( returnCallback != null ){
                                returnCallback.error(e.getMessage());
                                returnCallback = null;
                            }
                        });
    }

    void sendResponseFile(String message) throws Exception {
        byte[] decodedBytes = Base64.getDecoder().decode(message);

        File tempFile = createTempFile(decodedBytes);
        ParcelFileDescriptor pfd = ParcelFileDescriptor.open(tempFile, ParcelFileDescriptor.MODE_READ_ONLY);
        Payload payload = Payload.fromFile(pfd);

        sendResponse(payload);
    }

    void sendResponse(String message) throws Exception {
        sendResponse(Payload.fromBytes(message.getBytes()));
    }

    private void sendResponse(Payload payload) throws Exception{
        Log.d(TAG, "sendResponse called");
        if( targetEndpointId == null )
            throw new Error("not connected");

        client.sendPayload(targetEndpointId, payload)
                .addOnSuccessListener(
                        (Void unused) -> {
                            Log.d(TAG, "sendResponse OnSuccessListener");
                            if( returnCallback != null ){
                                returnCallback.success("OK");
                                returnCallback = null;
                            }
                        })
                .addOnFailureListener(
                        (Exception e) -> {
                            Log.d(TAG, "sendResponse OnFailureListener: " + e.getMessage());
                            if( returnCallback != null ){
                                returnCallback.error(e.getMessage());
                                returnCallback = null;
                            }
                        });
    }

    void stopDiscovery() {
        Log.d(TAG, "stopDiscovery called");
        if( targetEndpointId != null ) {
            client.disconnectFromEndpoint(targetEndpointId);
            targetEndpointId = null;
        }
        client.stopDiscovery();
        client.stopAllEndpoints();
        nowRole = null;
    }

    void disconnectDiscovery() {
        Log.d(TAG, "disconnectDiscovery called");
        stopDiscovery();
    }

    final ConnectionLifecycleCallback advertisingLifecycleCallback =
            new ConnectionLifecycleCallback() {
                @Override
                public void onConnectionInitiated(String endpointId, ConnectionInfo connectionInfo) {
                    Log.d(TAG, "advertisingLifecycleCallback.onConnectionInitiated (" + connectionInfo.getEndpointName() + ":" + endpointId + ")");
                    client.acceptConnection(endpointId, listener);
                    try {
                        JSONObject json = new JSONObject();
                        json.put("module", "LifecycleCallback");
                        json.put("callback", "onConnectionInitiated");
                        json.put("endpointId", endpointId);
                        json.put("endpointName", connectionInfo.getEndpointName());
                        sendMessageToJs(json);
                    }catch(Exception ex){
                        Log.e(TAG, ex.getMessage());
                    }
                }

                @Override
                public void onConnectionResult(String endpointId, ConnectionResolution result) {
                    Log.d(TAG, "advertisingLifecycleCallback.onConnectionResult(" + result.getStatus().getStatusCode() + ") endpointId=" + endpointId);
                    try {
                        JSONObject json = new JSONObject();
                        json.put("module", "LifecycleCallback");
                        json.put("callback", "onConnectionResult");
                        json.put("endpointId", endpointId);
                        switch(result.getStatus().getStatusCode()){
                            case ConnectionsStatusCodes.STATUS_OK: {
                                discoveredEndpointId.add(endpointId);
                                json.put("statusCode", "STATUS_OK");
                                break;
                            }
                            case ConnectionsStatusCodes.STATUS_CONNECTION_REJECTED: json.put("statusCode", "STATUS_CONNECTION_REJECTED"); break;
                            case ConnectionsStatusCodes.STATUS_ERROR: json.put("statusCode", "STATUS_ERROR"); break;
                            default: json.put("statusCode", "STATUS_UNKNOWN"); break;
                        }
                        sendMessageToJs(json);
                    }catch(Exception ex){
                        Log.e(TAG, ex.getMessage());
                    }
                }

                @Override
                public void onDisconnected(String endpointId) {
                    Log.d(TAG, "advertisingLifecycleCallback.onDisconnected (" + endpointId + ")");
                    discoveredEndpointId.remove(endpointId);
                    try {
                        JSONObject json = new JSONObject();
                        json.put("module", "LifecycleCallback");
                        json.put("callback", "onDisconnected");
                        json.put("endpointId", endpointId);
                        sendMessageToJs(json);
                    }catch(Exception ex){
                        Log.e(TAG, ex.getMessage());
                    }
                }
            };

    void startAdvertising(Strategy strategy, String serviceId, String userUuid) throws Exception {
        Log.d(TAG, "restartAdvertising called");

        nowRole = "advertising";
        discoveredEndpointId.clear();
        AdvertisingOptions advertisingOptions = new AdvertisingOptions.Builder().setStrategy(strategy).build();
        client
                .startAdvertising(userUuid, serviceId, advertisingLifecycleCallback, advertisingOptions)
                .addOnSuccessListener(
                        (Void unused) -> {
                            Log.d(TAG, "getConnectionsClient SuccessListener");
                            if( callback != null ){
                                try {
                                    JSONObject json = new JSONObject();
                                    json.put("module", "startAdvertising");
                                    json.put("serviceId", serviceId);
                                    json.put("callback", "OnSuccess");
                                    sendMessageToJs(json);
                                }catch(Exception ex){
                                    Log.e(TAG, ex.getMessage());
                                }
                            }
                        })
                .addOnFailureListener(
                        (Exception e) -> {
                            Log.d(TAG, "getConnectionsClient FailureListener: " + e.getMessage());
                            if( callback != null ){
                                try {
                                    JSONObject json = new JSONObject();
                                    json.put("module", "startAdvertising");
                                    json.put("serviceId", serviceId);
                                    json.put("callback", "OnFailure");
                                    json.put("message", e.getMessage());
                                    sendMessageToJs(json);
                                }catch(Exception ex){
                                    Log.e(TAG, ex.getMessage());
                                }
                            }
                        });
    }

    void disconnectAdvertising(){
        Log.d(TAG, "disconnectAdvertising called");
        stopAdvertising();
    }

    void disconnectFromEndpoint(String endpointId){
        client.disconnectFromEndpoint(endpointId);
    }

    void stopAdvertising(){
        Log.d(TAG, "stopAdvertising called");
        client.stopAllEndpoints();
        discoveredEndpointId.clear();
        client.stopAdvertising();
        nowRole = null;
    }
}
