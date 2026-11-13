package com.rabie.tv2
import android.content.DialogInterface
import android.content.Context;
import com.google.android.gms.cast.framework.*;
import java.util.List;
class CastOptionsProvider : OptionsProvider { public override fun getAdditionalSessionProviders(context: Context): MutableList<SessionProvider>? { return null; }
 public override fun getCastOptions(context: Context): CastOptions { return CastOptions.Builder().setReceiverApplicationId(      "CC1AD845"      ).build(); }

}
