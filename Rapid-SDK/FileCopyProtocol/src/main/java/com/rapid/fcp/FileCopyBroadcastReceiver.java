package com.rapid.fcp;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.rapid.fcp.key.Constants;

public class FileCopyBroadcastReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String senderPkg = intent.getStringExtra(Constants.KEY_SENDER_PKG);
        if (senderPkg == null || senderPkg.equals(context.getPackageName())) {
            return;
        }

        if (Constants.ACTION_FILE_WILL_COPY.equals(intent.getAction())) {
            TransferContext.getInstance().setSenderPkg(senderPkg);
        } else if (Constants.ACTION_FILE_ALREADY_COPIED.equals(intent.getAction())) {
            Intent it = new Intent(Constants.ACTION_FILE_CANCEL_COPY);
            it.putExtra(Constants.KEY_SENDER_PKG, context.getPackageName());
            context.sendBroadcast(it);
        } else if (Constants.ACTION_FILE_CANCEL_COPY.equals(intent.getAction())) {
            TransferContext.getInstance().setSenderPkg(null);
        }
    }
}
