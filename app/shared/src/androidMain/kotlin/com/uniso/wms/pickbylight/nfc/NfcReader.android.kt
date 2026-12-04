package com.uniso.wms.pickbylight.nfc

import android.app.Activity
import android.nfc.NfcAdapter

/** ReaderMode do Android: só lê o UID, nunca escreve na tag. */
object NfcReader {
    private var nfcAdapter: NfcAdapter? = null

    fun init(activity: Activity) {
        nfcAdapter = NfcAdapter.getDefaultAdapter(activity)
    }

    fun enableReaderMode(activity: Activity, callback: NfcAdapter.ReaderCallback) {
        nfcAdapter?.enableReaderMode(
            activity,
            callback,
            NfcAdapter.FLAG_READER_NFC_A or
                NfcAdapter.FLAG_READER_NFC_B or
                NfcAdapter.FLAG_READER_NFC_F or
                NfcAdapter.FLAG_READER_NFC_V or
                NfcAdapter.FLAG_READER_NO_PLATFORM_SOUNDS,
            null
        )
    }

    fun disableReaderMode(activity: Activity) {
        nfcAdapter?.disableReaderMode(activity)
    }
}
