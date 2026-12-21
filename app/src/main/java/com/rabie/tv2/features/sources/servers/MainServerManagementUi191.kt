package com.rabie.tv2.features.sources.servers

import android.content.Context.MODE_PRIVATE;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import androidx.appcompat.app.AlertDialog;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.FirebaseDatabase;
import java.net.HttpURLConnection;
import java.net.URL;
import org.json.JSONArray;
import org.json.JSONObject;
import com.rabie.tv2.features.login.LoginActivity
import com.rabie.tv2.domain.sources.ServerRepository
import com.rabie.tv2.features.main.util.*
import com.rabie.tv2.R

import com.rabie.tv2.features.sources.binding.MainServersScope191

import android.database.Cursor;
import android.net.Uri;
import android.os.*;
import android.provider.OpenableColumns;
import android.view.*;
import android.widget.*;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.google.android.gms.cast.framework.*;
import com.rabie.tv2.domain.model.ServerRecord as Server;
import java.io.*;
import java.util.*;
import com.rabie.tv2.application.*
import com.rabie.tv2.core.common.memory.*
import com.rabie.tv2.core.common.ui.PremiumDialogBuilder152
import com.rabie.tv2.features.catalogue.screen.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.player.player.MainPlayer.*
import com.rabie.tv2.features.player.recovery.*
import com.rabie.tv2.features.sources.m3u.*
import com.rabie.tv2.presentation.adapters.*
import com.rabie.tv2.presentation.adapters.CatalogueServerAdapter191
// Server management dialog and editor UI extracted from the source workflow facade.

internal fun MainServersScope191.getFileName(uri: Uri): String { var name: String =  ""      ; try { if (uri.getScheme().equals(      "content"      )) { var cursor: Cursor? = getContentResolver().query(uri, null, null, null, null); if (cursor != null && cursor.moveToFirst()) { var idx: Int = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME); if (idx != -1) name = cursor.getString(idx); cursor.close(); } } else name = uri.getLastPathSegment() ?: ""; } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }; return name; }

internal fun MainServersScope191.showServerForm(editServer: Server?, servers: MutableList<Server>, adapter: com.rabie.tv2.presentation.adapters.CatalogueServerAdapter191<Server>) { var formView: View = LayoutInflater.from(this).inflate(R.layout.dialog_server_form, null); var spinner: Spinner = formView.findViewById<Spinner>(R.id.spinner_type); var edtName: EditText = formView.findViewById(R.id.edt_name); var edtUrl: EditText = formView.findViewById(R.id.edt_url); var edtUser: EditText = formView.findViewById(R.id.edt_username); var edtPass: EditText = formView.findViewById(R.id.edt_password); var edtMac: EditText = formView.findViewById(R.id.edt_mac); var lblUrl: TextView = formView.findViewById(R.id.lbl_url); var lblUser: TextView = formView.findViewById(R.id.lbl_username); var lblPass: TextView = formView.findViewById(R.id.lbl_password); var lblMac: TextView = formView.findViewById(R.id.lbl_mac); var lblFile: TextView = formView.findViewById(R.id.lbl_file); var btnPickFile: Button = formView.findViewById(R.id.btn_pick_file); var btnSave: Button = formView.findViewById(R.id.btn_save); var btnCancel: Button = formView.findViewById(R.id.btn_cancel); var types: MutableList<String>? = arrayListOf(getString(R.string.server_local), getString(R.string.server_m3u), getString(R.string.server_github), getString(R.string.server_xtream), getString(R.string.server_mac)); var typeAdapter: ArrayAdapter<String> = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, types!!); spinner.setAdapter(typeAdapter); spinner.setOnItemSelectedListener(object : AdapterView.OnItemSelectedListener {override fun onItemSelected(p: AdapterView<*>, v: View, pos: Int, id: Long) { var isLocal: Boolean = (pos == 0); var isXtream: Boolean = (pos == 3); var isMac: Boolean = (pos == 4); lblUrl.setVisibility((if (isLocal) View.GONE else View.VISIBLE)); edtUrl.setVisibility((if (isLocal) View.GONE else View.VISIBLE)); lblFile.setVisibility((if (isLocal) View.VISIBLE else View.GONE)); btnPickFile.setVisibility((if (isLocal) View.VISIBLE else View.GONE)); lblUser.setVisibility((if (isXtream) View.VISIBLE else View.GONE)); edtUser.setVisibility((if (isXtream) View.VISIBLE else View.GONE)); lblPass.setVisibility((if (isXtream) View.VISIBLE else View.GONE)); edtPass.setVisibility((if (isXtream) View.VISIBLE else View.GONE)); lblMac.setVisibility((if (isMac) View.VISIBLE else View.GONE)); edtMac.setVisibility((if (isMac) View.VISIBLE else View.GONE)); }; public override fun onNothingSelected(p: AdapterView<*>){} }); if (editServer != null) { for (i in 0 until types!!.size) if (types[i].equals(editServer.type)) { spinner.setSelection(i); break; }; edtName.setText(editServer.name); edtUrl.setText((if (editServer.url != null) editServer.url else     ""    )); edtUser.setText((if (editServer.username != null) editServer.username else     ""    )); edtPass.setText((if (editServer.password != null) editServer.password else     ""    )); edtMac.setText((if (editServer.mac != null) editServer.mac else     ""    )); serverScreen191.selectedFilePath =(if (editServer.filePath != null) editServer.filePath else     ""    ); }; btnPickFile.setOnClickListener({ v ->  serverScreen191.filePicker.launch(      "*/*"      ) }); serverScreen191.formDialog = PremiumDialogBuilder152(this).setView(formView).setCancelable(true).create(); serverScreen191.formDialog.show(); btnSave.setOnClickListener({ v ->  try { var name: String = edtName.getText().toString().trim(); var type: String? = types[spinner.getSelectedItemPosition()]; var url: String = edtUrl.getText().toString().trim(); if (name!!.isEmpty()) { Toast.makeText(this,       "أدخل اسم السيرفر"      , Toast.LENGTH_SHORT).show(); return@setOnClickListener; }; if (!type!!.equals(getString(R.string.server_local)) && url!!.isEmpty() && serverScreen191.selectedFilePath.isEmpty()) { Toast.makeText(this,       "أدخل الرابط"      , Toast.LENGTH_SHORT).show(); return@setOnClickListener; }; var server: Server = (if (editServer != null) editServer else Server()); if (editServer == null) server.id = UUID.randomUUID().toString(); server.name = name; server.type = type; server.url = url; server.username = edtUser.getText().toString(); server.password = edtPass.getText().toString(); server.mac = edtMac.getText().toString(); server.filePath = serverScreen191.selectedFilePath; server.isActive =       "0"      ; if (editServer == null) servers!!.add(server); saveServersList(servers); if (adapter != null) adapter.notifyDataSetChanged(); Toast.makeText(this,       "✅ تم الحفظ"      , Toast.LENGTH_SHORT).show(); if (serverScreen191.formReady && serverScreen191.formDialog.isShowing()) serverScreen191.formDialog.dismiss(); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } }); btnCancel.setOnClickListener({ v ->  if (serverScreen191.formReady && serverScreen191.formDialog.isShowing()) serverScreen191.formDialog.dismiss(); }); }

internal fun MainServersScope191.showServerManager() { try { var dialogView: View = LayoutInflater.from(this).inflate(R.layout.dialog_server_manager, null); var rvServers: RecyclerView = dialogView.findViewById<RecyclerView>(R.id.rv_servers); var btnAdd: Button = dialogView.findViewById(R.id.btn_add_server); var btnCloud: Button = dialogView.findViewById(R.id.btn_cloud_servers); var servers: MutableList<Server> = getServersList(); rvServers.setLayoutManager(LinearLayoutManager(this)); var adapter: com.rabie.tv2.presentation.adapters.CatalogueServerAdapter191<Server> = this@showServerManager.createServerAdapter191(servers); rvServers.setAdapter(adapter); btnAdd.setOnClickListener({ v ->  showServerForm(null, servers, adapter) }); btnCloud.setOnClickListener({ v ->  showCloudServersDialog() });
var btnSpeed: Button = dialogView.findViewById(R.id.btn_speed_test); btnSpeed.setOnClickListener({ v -> pingServers(servers) }); serverScreen191.serverDialog = PremiumDialogBuilder152(this).setView(dialogView).setCancelable(true).create(); serverScreen191.serverDialog.show(); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } }
