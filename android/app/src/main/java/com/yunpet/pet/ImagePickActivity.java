package com.yunpet.pet;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

public class ImagePickActivity extends Activity {

    private static final int REQ_PICK = 3101;
    private boolean fromOverlay = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        fromOverlay = getIntent() != null && getIntent().getBooleanExtra("fromOverlay", false);
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("image/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(intent, REQ_PICK);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_PICK && resultCode == RESULT_OK
                && data != null && data.getData() != null) {
            Uri uri = data.getData();
            try {
                getContentResolver().takePersistableUriPermission(
                        uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (Exception ignored) {
            }
            Intent broadcast = new Intent("com.yunpet.pet.IMAGE_PICKED");
            broadcast.setPackage(getPackageName());
            broadcast.putExtra("uri", uri.toString());
            sendBroadcast(broadcast);
        }
        if (fromOverlay) {
            moveTaskToBack(true);
        }
        finish();
    }
}
