package com.rabie.tv2.features.sources.servers
import com.rabie.tv2.features.main.MainActivity

/** Row model for the server manager list (moved out of MainActivity; no behaviour change). */
class ServerItem {var name: String =     ""    ; var type: String =     ""    ; var host: String =     ""    ; var mac: String =     ""    ; var appType: String =     ""    ; constructor(name: String, type: String, host: String, mac: String, appType: String) {  this.name = name; this.type = type; this.host = host; this.mac = mac; this.appType = appType;  }}
