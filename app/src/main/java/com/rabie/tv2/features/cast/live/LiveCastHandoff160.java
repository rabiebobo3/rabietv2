package com.rabie.tv2.features.cast.live;
import com.rabie.tv2.features.main.runtime.*;
import com.rabie.tv2.domain.account.*;
/** Only resolved live HTTP(S) streams in an already-active Cast session may skip local preparation. */
public final class LiveCastHandoff160 {
 private LiveCastHandoff160() {}
 public static boolean canHandoff(boolean live, boolean casting, boolean connected, String resolved) {
  return live && casting && connected && LiveCastSource159.http(resolved);
 }
}
