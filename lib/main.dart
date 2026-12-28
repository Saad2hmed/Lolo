import 'dart:async';
import 'dart:convert';
import 'dart:io';
import 'dart:math';
import 'package:flutter/material.dart';
import 'package:shared_preferences/shared_preferences.dart';

final themeMode = ValueNotifier<ThemeMode>(ThemeMode.system);

Future<void> main() async {
  WidgetsFlutterBinding.ensureInitialized();
  final p = await SharedPreferences.getInstance();
  themeMode.value = switch (p.getString('theme')) {
    'light' => ThemeMode.light,
    'dark' => ThemeMode.dark,
    _ => ThemeMode.system,
  };
  runApp(const ShabaktyApp());
}

Future<void> setTheme(ThemeMode m) async {
  themeMode.value = m;
  final p = await SharedPreferences.getInstance();
  await p.setString('theme', m.name);
}

ThemeData shabaktyTheme(Brightness b) {
  final dark = b == Brightness.dark;
  final scheme = ColorScheme.fromSeed(seedColor: brown, brightness: b,
      surface: dark ? const Color(0xFF1E1611) : cream, primary: brown, secondary: gold);
  return ThemeData(
    useMaterial3: true,
    colorScheme: scheme,
    scaffoldBackgroundColor: scheme.surface,
    appBarTheme: const AppBarTheme(backgroundColor: brownDark,
        foregroundColor: Colors.white, centerTitle: true, elevation: 0,
        titleTextStyle: TextStyle(fontSize: 20, fontWeight: FontWeight.bold, color: Colors.white)),
    cardTheme: CardThemeData(elevation: 1,
        color: dark ? const Color(0xFF2A1E17) : Colors.white,
        shadowColor: brown.withValues(alpha: 0.15),
        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(20),
            side: BorderSide(color: dark ? brown : goldSoft, width: 1))),
    filledButtonTheme: FilledButtonThemeData(style: FilledButton.styleFrom(
      backgroundColor: brown, foregroundColor: Colors.white,
      minimumSize: const Size.fromHeight(56),
      textStyle: const TextStyle(fontSize: 18, fontWeight: FontWeight.bold),
      shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(16)))),
    inputDecorationTheme: InputDecorationTheme(
      filled: true,
      labelStyle: const TextStyle(color: brown),
      focusedBorder: OutlineInputBorder(borderRadius: BorderRadius.circular(14),
          borderSide: const BorderSide(color: gold, width: 2)),
      border: OutlineInputBorder(borderRadius: BorderRadius.circular(14),
          borderSide: const BorderSide(color: goldSoft))),
    progressIndicatorTheme: const ProgressIndicatorThemeData(color: gold),
    dividerTheme: const DividerThemeData(color: goldSoft),
  );
}

const brown = Color(0xFF6D4C41);
const brownDark = Color(0xFF4E342E);
const cream = Color(0xFFFFF8F0);
const gold = Color(0xFFC9A227);
const goldSoft = Color(0xFFF3E5C3);
const ink = Color(0xFF2E211C);

class ShabaktyApp extends StatelessWidget {
  const ShabaktyApp({super.key});
  @override
  Widget build(BuildContext context) {
    return ValueListenableBuilder<ThemeMode>(
      valueListenable: themeMode,
      builder: (_, mode, __) => MaterialApp(
        title: 'شبكتي',
        debugShowCheckedModeBanner: false,
        themeMode: mode,
        theme: shabaktyTheme(Brightness.light),
        darkTheme: shabaktyTheme(Brightness.dark),
        home: const Directionality(textDirection: TextDirection.rtl, child: HomePage()),
      ),
    );
  }
}

// ---------------- Router client (ported from the Java version) ----------------

class Hit {
  final String ep; final dynamic data;
  Hit(this.ep, this.data);
  Map<String, dynamic>? get obj => firstObject(data);
}

Map<String, dynamic>? firstObject(dynamic data) {
  if (data is Map<String, dynamic>) return data;
  if (data is List) {
    for (final e in data) { if (e is Map<String, dynamic>) return e; }
  }
  return null;
}

class RouterClient {
  String base = '';
  String addr = '';
  String sessionUser = '', sessionPass = '';
  bool loggedIn = false;
  bool _relogging = false, discoveryDone = false;
  final Map<String, String> cookieJar = {};
  String get cookie => cookieJar.entries.map((e) => '${e.key}=${e.value}').join('; ');
  final Map<String, String> diag = {};
  final Map<String, String> successEps = {};
  final Set<String> failedEps = {}; // skip known-bad paths on repeat loads
  final Map<String, Hit> hitCache = {};
  final Set<String> objNames = {};
  final Set<String> discoveredApis = {};
  final List<String> fetchedFiles = [];
  Map<String, dynamic>? cachedDev, cachedLan;
  String knownDev = 'لسه ما اتجربش', knownLan = 'لسه ما اتجربش';
  String lastHttpDiag = '';
  String? wifiEp, dnsEp;
  Map<String, dynamic>? wifiObj, dnsObj;

  static const wifiEps = ['/api/ntwk/wlan_basic','/api/ntwk/wlanbasic','/api/ntwk/wlan_ad','/api/ntwk/wlan_ssid','/api/ntwk/wlan_security','/api/ntwk/wlan','/api/ntwk/wifi_basic','/api/ntwk/wlan_config','/api/ntwk/wlaneffect','/api/ntwk/wlan_advance','/api/ntwk/wlanadvance'];
  static const deviceEps = ['/api/system/HostInfo','/api/ntwk/wlan_host','/api/ntwk/host_list','/api/ntwk/lan_device','/api/ntwk/dhcp_host','/api/ntwk/wlan_station','/api/system/hostinfo','/api/ntwk/user_device','/api/ntwk/lan_host_list','/api/ntwk/attached_device','/api/ntwk/wlan_client','/api/system/lan_device','/api/ntwk/macfilter_host','/api/app/qosclass_host','/api/system/device_count'];
  static const dslEps = ['/api/ntwk/dsl_status','/api/ntwk/dsl','/api/ntwk/dsl_info','/api/ntwk/wan_status','/api/ntwk/wan_info','/api/ntwk/line_status','/api/system/dsl_status','/api/ntwk/xdsl_status'];
  static const trafficEps = ['/api/ntwk/wan_statistics','/api/ntwk/traffic','/api/system/traffic','/api/ntwk/wan_info','/api/ntwk/wan_status','/api/ntwk/flow_statistics','/api/system/flow','/api/ntwk/statistics','/api/app/qosclass_host','/api/ntwk/wan','/api/ntwk/wan_statistics_info'];
  static const dnsEps = ['/api/ntwk/dns','/api/ntwk/dhcp_server','/api/ntwk/dhcp','/api/ntwk/lan_dns','/api/ntwk/dns_server','/api/system/dns'];
  static const rebootEps = ['/api/system/reboot','/api/system/restart','/api/ntwk/reboot','/api/system/device_reboot','/api/system/reset'];

  HttpClient _client() {
    // The DG8045 hangs on a TLS 1.3 ClientHello and needs legacy
    // renegotiation (the Java version worked by forcing TLSv1.2).
    final ctx = SecurityContext()
      ..minimumTlsProtocolVersion = TlsProtocolVersion.tls1_2
      ..allowLegacyUnsafeRenegotiation = true;
    ctx.setAlpnProtocols(['http/1.1'], false);
    final c = HttpClient(context: ctx);
    c.connectionTimeout = const Duration(seconds: 10);
    c.autoUncompress = false;
    // Accept the router's self-signed certificate only for the router address.
    c.badCertificateCallback = (cert, host, port) => host == addr;
    return c;
  }

  Future<String> http(String method, String path, {String? body, String? ctype, int timeoutSec = 10}) async {
    final client = _client();
    try {
      final req = await client.openUrl(method, Uri.parse(base + path))
          .timeout(Duration(seconds: timeoutSec));
      req.persistentConnection = false;
      req.headers.set('Connection', 'close');
      req.headers.set('User-Agent', 'Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 Chrome/120 Mobile Safari/537.36');
      req.headers.set('Referer', '$base/html/advance.html');
      req.headers.set('Accept', 'application/json, text/javascript, */*; q=0.01');
      req.headers.set('Accept-Language', 'ar,en;q=0.8');
      if (path.contains('/api/')) req.headers.set('X-Requested-With', 'XMLHttpRequest');
      if (cookie.isNotEmpty) req.headers.set('Cookie', cookie);
      if (body != null) {
        req.headers.set('Content-Type', ctype ?? 'application/json');
        final bodyBytes = utf8.encode(body);
        // The router does not understand chunked request bodies; Java's
        // HttpURLConnection sent a Content-Length, so do the same here.
        req.contentLength = bodyBytes.length;
        req.add(bodyBytes);
      }
      final resp = await req.close().timeout(Duration(seconds: timeoutSec));
      // Merge every Set-Cookie by name; never let one reply wipe the session.
      for (final sc in resp.headers['set-cookie'] ?? const <String>[]) {
        final pair = sc.split(';').first.trim();
        final eq = pair.indexOf('=');
        if (eq > 0) {
          final name = pair.substring(0, eq).trim();
          final val = pair.substring(eq + 1).trim();
          if (val.isNotEmpty && val.toLowerCase() != 'deleted') cookieJar[name] = val;
        }
      }
      final bytes = await resp.fold<List<int>>([], (a, b) => a..addAll(b))
          .timeout(Duration(seconds: timeoutSec));
      var data = bytes;
      if (data.length > 2 && data[0] == 0x1F && data[1] == 0x8B) {
        try { data = gzip.decode(data); } catch (_) {}
      }
      final text = utf8.decode(data, allowMalformed: true);
      final snippet = text.replaceAll(RegExp(r'\s+'), ' ').trim();
      lastHttpDiag = 'حالة ${resp.statusCode}، نوع ${resp.headers.contentType ?? '؟'}، '
          'طول ${text.length}، أوله: ${snippet.length > 100 ? snippet.substring(0, 100) : snippet}';
      if (resp.statusCode >= 400) throw Exception('الراوتر رد بخطأ ${resp.statusCode}');
      return text;
    } finally {
      client.close(force: true);
    }
  }

  String? meta(String html, String name) {
    var m = RegExp('name="$name"\\s+content="([^"]*)"').firstMatch(html);
    if (m != null) return m.group(1);
    m = RegExp('content="([^"]*)"\\s+name="$name"').firstMatch(html);
    return m?.group(1);
  }

  String rsaEncrypt(String pass, String nHex, String eHex) {
    final b64 = base64Encode(utf8.encode(pass));
    final n = BigInt.parse(nHex, radix: 16);
    final e = BigInt.parse(eHex, radix: 16);
    final k = (n.bitLength + 7) ~/ 8;
    final msg = utf8.encode(b64);
    final rnd = Random.secure();
    final ps = List<int>.generate(k - msg.length - 3, (_) {
      var v = 0; while (v == 0) { v = rnd.nextInt(256); } return v;
    });
    final em = <int>[0, 2, ...ps, 0, ...msg];
    var m = BigInt.zero;
    for (final b in em) { m = (m << 8) | BigInt.from(b); }
    final c = m.modPow(e, n);
    return c.toRadixString(16).padLeft(nHex.length, '0');
  }

  Map<String, dynamic> unwrap(String resp) {
    final a = resp.indexOf('{'), b = resp.lastIndexOf('}');
    if (a < 0 || b < a) throw Exception('رد غير مفهوم من الراوتر [$lastHttpDiag]');
    return jsonDecode(resp.substring(a, b + 1)) as Map<String, dynamic>;
  }

  dynamic parseAny(String resp) {
    final a = resp.indexOf('{'), b = resp.lastIndexOf('}');
    final c = resp.indexOf('['), d = resp.lastIndexOf(']');
    try {
      if (c >= 0 && (a < 0 || c < a) && d > c) return jsonDecode(resp.substring(c, d + 1));
      if (a >= 0 && b > a) return jsonDecode(resp.substring(a, b + 1));
    } catch (_) {}
    return null;
  }

  bool isError(dynamic data) {
    if (data is Map) {
      if (data.isEmpty) return true;
      final cat = '${data['errorCategory'] ?? ''}';
      if (cat.isNotEmpty && cat != 'ok') return true;
      if (data.containsKey('error') && data.length <= 2) {
        final e = '${data['error']}';
        return !(e.isEmpty || e == '0');
      }
    }
    return false;
  }

  Future<String> login(String address, String user, String pass) async {
    addr = address;
    try {
      return await _loginWith('https://$address', user, pass);
    } on TimeoutException {
      // Fall back to plain http; the router redirects to https itself.
      cookieJar.clear();
      return _loginWith('http://$address', user, pass);
    } on SocketException {
      cookieJar.clear();
      return _loginWith('http://$address', user, pass);
    } on HandshakeException {
      cookieJar.clear();
      return _loginWith('http://$address', user, pass);
    }
  }

  Future<String> _loginWith(String baseUrl, String user, String pass) async {
    base = baseUrl;
    final page = await http('GET', '/');
    final csrfParam = meta(page, 'csrf_param');
    final csrfToken = meta(page, 'csrf_token');
    final n = meta(page, 'n'), e = meta(page, 'e');
    if (csrfParam == null || n == null || e == null) {
      throw Exception('صفحة الراوتر مش زي المتوقع، اتأكد من العنوان');
    }
    final body = jsonEncode({
      'csrf': {'csrf_param': csrfParam, 'csrf_token': csrfToken},
      'data': {'UserName': user, 'Password': rsaEncrypt(pass, n, e)},
    });
    final resp = await http('POST', '/api/system/user_login',
        body: body, ctype: 'application/json;charset=UTF-8;enp');
    final cat = '${unwrap(resp)['errorCategory'] ?? ''}';
    if (cat == 'ok') {
      loggedIn = true;
      sessionUser = user; sessionPass = pass;
      unawaited(probeKnownGood()); // home opens now; data fills in behind
      return 'ok';
    }
    return cat;
  }

  Future<void> probeKnownGood() async {
    await Future.wait([_probeDev(), _probeLan()]);
  }

  Future<void> _probeDev() async {
    try {
      cachedDev = unwrap(await http('GET', '/api/system/deviceinfo'));
      knownDev = '✅ نجح (${cachedDev?['DeviceName'] ?? '?'})';
      diag['/api/system/deviceinfo'] = knownDev;
      successEps['/api/system/deviceinfo'] = knownDev;
    } catch (ex) {
      knownDev = '❌ ${shortErr(ex)}';
      diag['/api/system/deviceinfo'] = knownDev;
    }
  }

  Future<void> _probeLan() async {
    try {
      cachedLan = unwrap(await http('GET', '/api/ntwk/lan_host'));
      knownLan = '✅ نجح';
      diag['/api/ntwk/lan_host'] = knownLan;
      successEps['/api/ntwk/lan_host'] = knownLan;
    } catch (ex) {
      knownLan = '❌ ${shortErr(ex)}';
      diag['/api/ntwk/lan_host'] = knownLan;
    }
  }

  Future<bool> relogin() async {
    if (_relogging || sessionPass.isEmpty) return false;
    _relogging = true;
    try {
      final page = await http('GET', '/');
      final csrfParam = meta(page, 'csrf_param');
      final csrfToken = meta(page, 'csrf_token');
      final n = meta(page, 'n'), e = meta(page, 'e');
      if (csrfParam == null || n == null || e == null) return false;
      final body = jsonEncode({
        'csrf': {'csrf_param': csrfParam, 'csrf_token': csrfToken},
        'data': {'UserName': sessionUser, 'Password': rsaEncrypt(sessionPass, n, e)},
      });
      final resp = await http('POST', '/api/system/user_login',
          body: body, ctype: 'application/json;charset=UTF-8;enp');
      final ok = '${unwrap(resp)['errorCategory'] ?? ''}' == 'ok';
      diag['إعادة الدخول'] = ok ? '✅ نجحت' : '❌ فشلت';
      if (ok) unawaited(probeKnownGood());
      return ok;
    } catch (ex) {
      diag['إعادة الدخول'] = '❌ ${shortErr(ex)}';
      return false;
    } finally { _relogging = false; }
  }

  void extractApis(String text) {
    for (final m in RegExp(r'/api/[a-zA-Z0-9_/.-]+').allMatches(text)) {
      var p = m.group(0)!;
      while (p.endsWith('.') || p.endsWith('-')) { p = p.substring(0, p.length - 1); }
      if (p.length > 5) discoveredApis.add(p);
    }
    for (final m in RegExp(r'''objName\s*[:=]\s*['"]([a-zA-Z0-9_/.-]+)['"]''').allMatches(text)) {
      objNames.add(m.group(1)!);
    }
    for (final m in RegExp(r'''['"]((?:ntwk|system|language|voice|app)/[a-zA-Z0-9_.-]+)['"]''').allMatches(text)) {
      discoveredApis.add('/api/${m.group(1)}');
    }
  }

  Future<void> discoverApis() async {
    if (discoveryDone) return;
    discoveryDone = true;
    try {
      final queue = <String>{'/html/advance.html', '/', '/js/menu.js', '/js/customer.js', '/js/exember.js',
        '/html/wlan_setup_view.js', '/html/wlan_access_view.js', '/html/landevices_view.js',
        '/html/lan_setup_view.js', '/html/parent_control_view.js', '/html/network_security_view.js',
        '/html/device_info_view.js', '/html/device_mngt_view.js', '/html/diagnose_overview_view.js',
        '/html/wan_setup_view.js', '/html/network_service_view.js', '/html/nat_view.js'};
      final seen = <String>{};
      while (queue.isNotEmpty && fetchedFiles.length < 16) {
        final path = queue.first; queue.remove(path);
        if (!seen.add(path)) continue;
        final low = path.toLowerCase();
        if (low.contains('jquery') || low.contains('html5') || low.endsWith('json.js') ||
            low.endsWith('.css') || low.endsWith('.png') || low.endsWith('.jpg')) continue;
        try {
          final code = await http('GET', path, timeoutSec: 4);
          fetchedFiles.add('$path (${code.length})');
          extractApis(code);
          for (final m in RegExp(r'''(?:src|href)="([^"]+)"|['"](/?(?:html|js|lang|lib)/[a-zA-Z0-9_/.-]+)['"]''').allMatches(code)) {
            var ref = m.group(1) ?? m.group(2);
            if (ref == null) continue;
            final q = ref.indexOf('?');
            if (q > 0) ref = ref.substring(0, q);
            if (!ref.startsWith('/')) ref = '/$ref';
            final rl = ref.toLowerCase();
            if ((rl.endsWith('.js') || rl.endsWith('.html') || rl.endsWith('.htm') || rl.endsWith('.jgz')) &&
                !seen.contains(ref)) queue.add(ref);
          }
        } catch (_) {}
      }
      for (final name in objNames) {
        discoveredApis.add('/api/$name');
        if (!name.contains('/')) {
          discoveredApis.add('/api/ntwk/$name');
          discoveredApis.add('/api/system/$name');
        }
      }
      diag['اكتشاف API من ملفات الواجهة'] =
          'ملفات: ${fetchedFiles.length}، objName: ${objNames.length}، مسارات: ${discoveredApis.length}';
      await probeDiscovered();
    } catch (_) {}
  }

  int probePriority(String ep) {
    final l = ep.toLowerCase();
    const keys = ['macfilter','qosclass','host','device','wlan','wifi','dsl','wan','traffic','flow','statistic','dns','dhcp','channel'];
    for (var i = 0; i < keys.length; i++) { if (l.contains(keys[i])) return i; }
    return keys.length;
  }

  Future<void> probeDiscovered() async {
    var tried = 0;
    final ordered = discoveredApis.toList()
      ..sort((a, b) => probePriority(a).compareTo(probePriority(b)));
    for (final ep in ordered) {
      if (tried >= 40) break;
      if (ep.contains('logout') || ep.contains('user_login') || ep.contains('usbdevice')) continue;
      tried++;
      try {
        final resp = await http('GET', ep, timeoutSec: 3);
        final data = parseAny(resp);
        if (data != null && !isError(data)) {
          var snip = resp.replaceAll(RegExp(r'\s+'), ' ').trim();
          if (snip.length > 160) snip = snip.substring(0, 160);
          successEps[ep] = snip;
          diag[ep] = '✅ $snip';
        }
      } catch (_) {}
    }
    diag['المسارات الناجحة'] = '${successEps.length} من $tried اتجربت';
  }

  String shortErr(Object ex) {
    if (ex is TimeoutException) return 'الراوتر ما ردش في الوقت المناسب، جرّب تاني';
    if (ex is HandshakeException) return 'مشكلة في الاتصال الآمن بالراوتر';
    if (ex is SocketException) return 'مش قادر أوصل للراوتر على الشبكة';
    var m = ex.toString().replaceFirst('Exception: ', '');
    return m.length > 220 ? m.substring(0, 220) : m;
  }

  /// Known-good first (cached), then candidates in small parallel batches.
  /// Failed paths are remembered so repeat loads are fast. Discovery runs
  /// lazily, only when the known candidates all fail.
  Future<Hit?> tryEndpoints(List<String> candidates, List<String> keywords) async {
    final key = candidates.first;
    final cached = hitCache[key];
    if (cached != null) {
      try {
        final resp = await http('GET', cached.ep, timeoutSec: 6);
        final data = parseAny(resp);
        if (data != null && !isError(data)) return Hit(cached.ep, data);
      } catch (_) { hitCache.remove(key); }
    }
    for (var attempt = 0; attempt < 2; attempt++) {
      final eps = <String>[];
      void addFrom(Iterable<String> src) {
        for (final d in src) {
          final low = d.toLowerCase();
          if (keywords.any(low.contains) && !eps.contains(d) && !failedEps.contains(d)) eps.add(d);
        }
      }
      addFrom(successEps.keys);
      addFrom(discoveredApis);
      for (final c in candidates) { if (!eps.contains(c) && !failedEps.contains(c)) eps.add(c); }
      // Batches of 3 in parallel; first valid reply in batch order wins.
      for (var i = 0; i < eps.length; i += 3) {
        final batch = eps.skip(i).take(3).toList();
        final results = await Future.wait(batch.map((ep) async {
          try {
            final resp = await http('GET', ep, timeoutSec: 5);
            final data = parseAny(resp);
            if (data != null && !isError(data)) return Hit(ep, data);
            diag[ep] = '❌ رد غير صالح';
          } catch (ex) {
            diag[ep] = '❌ ${shortErr(ex)}';
          }
          failedEps.add(ep);
          return null;
        }));
        for (final hit in results) {
          if (hit != null) {
            diag[hit.ep] = '✅ رد بنجاح';
            successEps[hit.ep] = '✅ رد بنجاح';
            failedEps.remove(hit.ep);
            hitCache[key] = hit;
            return hit;
          }
        }
      }
      if (attempt == 0) {
        if (!discoveryDone) { await discoverApis(); continue; }
        if (!await relogin()) break;
        failedEps.clear();
      }
    }
    return null;
  }

  Future<String> writeTo(String ep, Map<String, dynamic> dataObj) async {
    final page = await http('GET', '/');
    final csrfParam = meta(page, 'csrf_param');
    final csrfToken = meta(page, 'csrf_token');
    final body = <String, dynamic>{'data': dataObj};
    if (csrfParam != null) body['csrf'] = {'csrf_param': csrfParam, 'csrf_token': csrfToken};
    final resp = await http('POST', ep, body: jsonEncode(body),
        ctype: 'application/json;charset=UTF-8;enp');
    diag['POST $ep'] = resp.length > 120 ? resp.substring(0, 120) : resp;
    return resp;
  }

  bool writeOk(String resp) {
    final data = parseAny(resp);
    if (data == null) return resp.trim().isEmpty;
    if (data is Map) {
      final cat = '${data['errorCategory'] ?? ''}';
      if (cat == 'ok') return true;
      if (cat.isNotEmpty) return false;
      if (data.containsKey('error')) {
        final e = '${data['error']}';
        return e.isEmpty || e == '0' || e.toLowerCase() == 'ok';
      }
      return true;
    }
    return true;
  }
}

// ---------------- Data helpers ----------------

void collectObjects(dynamic data, List<Map<String, dynamic>> out) {
  if (data is Map<String, dynamic>) {
    out.add(data);
    for (final v in data.values) collectObjects(v, out);
  } else if (data is List) {
    for (final e in data) collectObjects(e, out);
  }
}

String? findKey(Map<String, dynamic>? o, List<String> needles) {
  if (o == null) return null;
  for (final needle in needles) {
    for (final k in o.keys) {
      if (k.toLowerCase().contains(needle) && o[k] is! Map && o[k] is! List) return k;
    }
  }
  return null;
}

String pick(Map<String, dynamic> o, List<String> names) {
  for (final n in names) {
    for (final k in o.keys) {
      if (k.toLowerCase().contains(n) && o[k] != null && o[k] is! Map && o[k] is! List) {
        final s = '${o[k]}';
        if (s.isNotEmpty) return s;
      }
    }
  }
  return '';
}

String findValue(dynamic data, List<String> wanted) {
  if (data is Map<String, dynamic>) {
    for (final w in wanted) {
      for (final k in data.keys) {
        final v = data[k];
        if (k.toLowerCase().contains(w) && v != null && v is! Map && v is! List) {
          final s = '$v';
          if (s.isNotEmpty && s != '0') return s;
        }
      }
    }
    for (final v in data.values) {
      final deep = findValue(v, wanted);
      if (deep.isNotEmpty) return deep;
    }
  } else if (data is List) {
    for (final e in data) {
      final deep = findValue(e, wanted);
      if (deep.isNotEmpty) return deep;
    }
  }
  return '';
}

String arabicLabel(String key) {
  final lk = key.toLowerCase();
  if (lk.contains('ssid')) return 'اسم الشبكة';
  if (lk.contains('channel')) return 'القناة';
  if (lk.contains('password') || lk.contains('psk') || lk.contains('passphrase')) return 'كلمة السر';
  if (lk.contains('txpower') || lk.contains('signal') || lk.contains('strength')) return 'قوة الإشارة';
  if (lk.contains('maxstation') || lk.contains('maxsta') || lk.contains('maxclient')) return 'أقصى عدد أجهزة';
  if (lk.contains('downstream') || lk.contains('download')) return 'سرعة التحميل';
  if (lk.contains('upstream') || lk.contains('upload')) return 'سرعة الرفع';
  if (lk.contains('dns')) return 'DNS';
  if (lk.contains('status') || lk.contains('state')) return 'الحالة';
  if (lk.contains('enable')) return '$key (مفعّل؟)';
  return key;
}

String pretty(dynamic data, [int depth = 0]) {
  final sb = StringBuffer();
  final pad = '  ' * depth;
  if (data is Map<String, dynamic>) {
    data.forEach((k, v) {
      if (v is Map || v is List) {
        sb.writeln('$pad${arabicLabel(k)}:');
        sb.write(pretty(v, depth + 1));
      } else {
        sb.writeln('$pad${arabicLabel(k)}: $v');
      }
    });
  } else if (data is List) {
    for (final e in data) sb.write(pretty(e, depth));
  } else if (data != null) {
    sb.writeln('$pad$data');
  }
  return sb.toString();
}

List<Map<String, dynamic>> findDeviceList(dynamic data) {
  var best = <Map<String, dynamic>>[];
  void walk(dynamic d) {
    if (d is List) {
      final objs = d.whereType<Map<String, dynamic>>().toList();
      final looks = objs.isNotEmpty && objs.first.keys.any((k) {
        final lk = k.toLowerCase();
        return lk.contains('mac') || lk.contains('ip') || lk.contains('host') || lk.contains('name');
      });
      if (objs.length > best.length && looks) best = objs;
      for (final e in d) walk(e);
    } else if (d is Map) {
      for (final v in d.values) walk(v);
    }
  }
  walk(data);
  return best;
}

// ---------------- UI ----------------

class HomePage extends StatefulWidget {
  const HomePage({super.key});
  @override
  State<HomePage> createState() => _HomePageState();
}

class _HomePageState extends State<HomePage> {
  final client = RouterClient();
  static const routerAddr = '192.168.1.1';
  final userC = TextEditingController(text: 'admin');
  final passC = TextEditingController();
  bool remember = false, busy = false;
  String status = '';

  @override
  void initState() {
    super.initState();
    _loadPrefs();
  }

  Future<void> _loadPrefs() async {
    final p = await SharedPreferences.getInstance();
    setState(() {
      userC.text = p.getString('user') ?? 'admin';
      remember = p.getBool('remember') ?? false;
      if (remember) passC.text = p.getString('pass') ?? '';
    });
  }

  Future<void> _login() async {
    const addr = routerAddr;
    final user = userC.text.trim(), pass = passC.text;
    if (user.isEmpty || pass.isEmpty) {
      setState(() => status = 'اكتب اسم المستخدم وكلمة السر الأول');
      return;
    }
    final p = await SharedPreferences.getInstance();
    await p.setString('user', user);
    await p.setBool('remember', remember);
    if (remember) { await p.setString('pass', pass); } else { await p.remove('pass'); }
    setState(() { busy = true; status = 'جاري الاتصال بالراوتر...'; });
    try {
      final cat = await client.login(addr, user, pass);
      if (cat == 'ok') {
        setState(() => status = 'الاتصال تم ✅ اختار قسم');
      } else if (cat == 'user_pass_err') {
        setState(() => status = 'اسم المستخدم أو كلمة السر غلط، جرّب تاني');
      } else {
        setState(() => status = 'الراوتر رفض الدخول: $cat');
      }
    } catch (ex) {
      setState(() => status =
          'مش قادر أوصل للراوتر. اتأكد إنك على واي فاي البيت.\n(${client.shortErr(ex)})');
    } finally {
      if (mounted) setState(() => busy = false);
    }
  }

  void _open(Widget page) {
    Navigator.of(context).push(MaterialPageRoute(
      builder: (_) => Directionality(textDirection: TextDirection.rtl, child: page)));
  }

  @override
  Widget build(BuildContext context) {
    final sections = <(IconData, String, String, Widget)>[
      (Icons.people_alt_outlined, 'الأجهزة المتصلة', 'شوف واحظر أي جهاز', DevicesPage(client: client)),
      (Icons.speed_outlined, 'الاستهلاك اليومي', 'كام جيجا النهاردة', UsagePage(client: client)),
      (Icons.shield_outlined, 'حجب DNS', 'حماية وحجب المحتوى', DnsPage(client: client)),
      (Icons.settings_outlined, 'إعدادات الواي فاي', 'القناة واسم الشبكة', WifiPage(client: client)),
      (Icons.cable_outlined, 'معلومات خط DSL', 'حالة الخط والسرعة', DslPage(client: client)),
      (Icons.router_outlined, 'بيانات الراوتر', 'الموديل والإصدار', InfoPage(client: client)),
      (Icons.restart_alt, 'إعادة تشغيل الراوتر', 'ريستارت عند الحاجة', RebootPage(client: client)),
      (Icons.speed, 'اختبار سرعة الشبكة', 'تنزيل ورفع وبينج', SpeedPage(client: client)),
      (Icons.monitor_heart_outlined, 'التشخيص', 'حالة الخدمات والمسارات', DiagPage(client: client)),
    ];
    return Scaffold(
      appBar: AppBar(
        toolbarHeight: 92,
        shape: const RoundedRectangleBorder(
            borderRadius: BorderRadius.vertical(bottom: Radius.circular(28))),
        title: const Row(mainAxisAlignment: MainAxisAlignment.center, children: [
          Icon(Icons.wifi, size: 34, color: goldSoft),
          SizedBox(width: 12),
          Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
            Text('شبكتي', style: TextStyle(fontSize: 30, fontWeight: FontWeight.bold, color: Colors.white)),
            Text('اتحكم في راوترك بنفسك', style: TextStyle(fontSize: 14, color: goldSoft)),
          ]),
        ]),
      ),
      body: ListView(
        padding: const EdgeInsets.all(16),
        children: [
          if (!client.loggedIn) ...[
            Card(child: Padding(
              padding: const EdgeInsets.all(16),
              child: Column(crossAxisAlignment: CrossAxisAlignment.stretch, children: [
                const Row(children: [Icon(Icons.router, color: gold, size: 32), SizedBox(width: 10), Text('تسجيل الدخول على الراوتر', style: TextStyle(fontSize: 22, fontWeight: FontWeight.bold))]),
                const SizedBox(height: 16),
                TextField(controller: userC, decoration: const InputDecoration(labelText: 'اسم المستخدم')),
                const SizedBox(height: 12),
                TextField(controller: passC, obscureText: true,
                    decoration: const InputDecoration(labelText: 'كلمة السر')),
                CheckboxListTile(
                  value: remember, onChanged: (v) => setState(() => remember = v ?? false),
                  title: const Text('احفظ كلمة السر على الموبايل'), controlAffinity: ListTileControlAffinity.leading),
                FilledButton(onPressed: busy ? null : _login,
                    child: Text(busy ? 'جاري الاتصال...' : 'دخول')),
              ]),
            )),
            const SizedBox(height: 12),
            const Text('لازم موبايلك يكون متصل بواي فاي البيت عشان التطبيق يوصل للراوتر.',
                textAlign: TextAlign.center),
          ] else ...[
            Card(child: Padding(padding: const EdgeInsets.all(20),
              child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
                const Text('حالة الشبكة', style: TextStyle(fontSize: 22, fontWeight: FontWeight.bold)),
                const SizedBox(height: 6),
                Text(client.cachedDev?['DeviceName'] != null
                    ? 'متصل • ${client.cachedDev!['DeviceName']}'
                    : 'متصل بالراوتر', style: const TextStyle(fontSize: 16, color: brown)),
                const SizedBox(height: 14),
                Container(padding: const EdgeInsets.symmetric(horizontal: 22, vertical: 7),
                  decoration: BoxDecoration(color: gold, borderRadius: BorderRadius.circular(24)),
                  child: const Text('متصل ✅', style: TextStyle(color: Colors.white, fontWeight: FontWeight.bold))),
              ]))),
            const SizedBox(height: 16),
            for (final sec in sections) ...[
              Card(child: InkWell(borderRadius: BorderRadius.circular(20),
                onTap: () => _open(sec.$4),
                child: Padding(padding: const EdgeInsets.symmetric(horizontal: 18, vertical: 16),
                  child: Row(children: [
                    Container(width: 58, height: 58,
                      decoration: const BoxDecoration(color: goldSoft, shape: BoxShape.circle),
                      child: Icon(sec.$1, size: 30, color: brownDark)),
                    const SizedBox(width: 16),
                    Expanded(child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
                      Text(sec.$2, style: const TextStyle(fontSize: 19, fontWeight: FontWeight.bold)),
                      const SizedBox(height: 3),
                      Text(sec.$3, style: const TextStyle(fontSize: 14, color: brown)),
                    ])),
                    const Icon(Icons.chevron_left, color: brown),
                  ])))),
              const SizedBox(height: 12),
            ],
          ],
          if (status.isNotEmpty) ...[
            const SizedBox(height: 16),
            Text(status, textAlign: TextAlign.center, style: const TextStyle(fontSize: 16)),
          ],
        ],
      ),
      bottomNavigationBar: client.loggedIn
          ? NavigationBar(
              indicatorColor: goldSoft,
              selectedIndex: 0,
              onDestinationSelected: (i) {
                if (i == 1) _open(DiagPage(client: client));
                if (i == 2) _open(const ThemePage());
              },
              destinations: const [
                NavigationDestination(icon: Icon(Icons.home_outlined, color: brownDark), label: 'الرئيسية'),
                NavigationDestination(icon: Icon(Icons.monitor_heart_outlined, color: brownDark), label: 'النشاط'),
                NavigationDestination(icon: Icon(Icons.settings_outlined, color: brownDark), label: 'الإعدادات'),
              ],
            )
          : null,
    );
  }
}

Future<bool> confirmDialog(BuildContext context, String title, String msg) async {
  final r = await showDialog<bool>(context: context, builder: (_) => Directionality(
    textDirection: TextDirection.rtl,
    child: AlertDialog(
      title: Text(title), content: Text(msg),
      actions: [
        TextButton(onPressed: () => Navigator.pop(context, false), child: const Text('إلغاء')),
        FilledButton(onPressed: () => Navigator.pop(context, true), child: const Text('أيوه، نفّذ')),
      ],
    )));
  return r ?? false;
}

abstract class SectionPage extends StatefulWidget {
  final RouterClient client;
  const SectionPage({super.key, required this.client});
}

mixin SectionState<T extends SectionPage> on State<T> {
  bool loading = true;
  String info = '';
  RouterClient get client => widget.client;

  void setInfo(String s) { if (mounted) setState(() { info = s; loading = false; }); }
  void sectionError(String title) => setInfo(
      '$title\n\n⚠️ لسه مش قادرين نوصل لخدمة القسم ده في راوترك.\n'
      'افتح قسم «التشخيص» وابعت سكرين شوت من فوق، وهنصلحها.');

  Widget body(String title, List<Widget> children) {
    return Scaffold(
      appBar: AppBar(title: Text(title)),
      body: loading
          ? const Center(child: Column(mainAxisSize: MainAxisSize.min, children: [CircularProgressIndicator(), SizedBox(height: 16), Text('جاري التحميل من الراوتر...', style: TextStyle(fontSize: 16))]))
          : ListView(padding: const EdgeInsets.all(16), children: [
              if (info.isNotEmpty)
                Card(child: Padding(padding: const EdgeInsets.all(16),
                    child: SelectableText(info, style: const TextStyle(fontSize: 16, height: 1.5)))),
              const SizedBox(height: 12),
              ...children,
            ]),
    );
  }
}

// ---- Wi-Fi ----
class WifiPage extends SectionPage { const WifiPage({super.key, required super.client});
  @override State<WifiPage> createState() => _WifiState(); }
class _WifiState extends State<WifiPage> with SectionState {
  final Map<String, TextEditingController> fields = {};
  final Map<String, String> keys = {};
  @override void initState() { super.initState(); _load(); }
  Future<void> _load() async {
    final hit = await client.tryEndpoints(RouterClient.wifiEps, ['wlan', 'wifi', 'ssid']);
    if (hit == null || hit.obj == null) { sectionError('📶 إعدادات الواي فاي'); return; }
    client.wifiEp = hit.ep;
    client.wifiObj = _deepest(hit.data) ?? hit.obj;
    _addField('اسم الشبكة (SSID)', 'ssid', ['ssid', 'name']);
    _addField('كلمة سر الواي فاي', 'pass', ['password', 'psk', 'key', 'passphrase']);
    _addField('القناة (0 أو auto = تلقائي)', 'channel', ['channel']);
    _addField('قوة الإشارة', 'power', ['txpower', 'power', 'signal', 'strength']);
    _addField('أقصى عدد أجهزة متصلة', 'maxsta', ['maxstation', 'maxsta', 'maxclient', 'maxuser', 'maxassoc']);
    _addField('تحديد سرعة الواي فاي', 'rate', ['ratelimit', 'bandwidth', 'speedlimit', 'maxrate']);
    setInfo(pretty(client.wifiObj));
  }
  Map<String, dynamic>? _deepest(dynamic data) {
    final all = <Map<String, dynamic>>[];
    collectObjects(data, all);
    Map<String, dynamic>? best; var bestScore = -1;
    for (final o in all) {
      var score = 0;
      for (final k in o.keys) {
        final lk = k.toLowerCase();
        if (lk.contains('ssid')) score += 3;
        if (lk.contains('channel')) score += 2;
        if (lk.contains('password') || lk.contains('key')) score += 1;
        if (lk.contains('station') || lk.contains('max')) score += 1;
      }
      if (score > bestScore) { bestScore = score; best = o; }
    }
    return bestScore > 0 ? best : null;
  }
  void _addField(String label, String id, List<String> needles) {
    final key = findKey(client.wifiObj, needles);
    if (key == null) return;
    keys[id] = key;
    fields[label] = TextEditingController(text: '${client.wifiObj![key] ?? ''}');
  }
  Future<void> _save() async {
    if (!await confirmDialog(context, 'حفظ إعدادات الواي فاي',
        'هيتطبق التعديل على الراوتر، والأجهزة ممكن تفصل وتتصل تاني. متأكد؟')) return;
    setState(() => loading = true);
    try {
      final data = Map<String, dynamic>.from(client.wifiObj!);
      fields.forEach((label, c) {
        final id = keys.keys.firstWhere((k) => fields[label] == c, orElse: () => '');
        final key = keys[id];
        if (key == null) return;
        final old = data[key], v = c.text.trim();
        if (old is num) { data[key] = int.tryParse(v) ?? v; }
        else if (old is bool) { data[key] = v.toLowerCase() == 'true'; }
        else { data[key] = v; }
      });
      final resp = await client.writeTo(client.wifiEp!, data);
      setInfo(client.writeOk(resp)
          ? '📶 اتحفظت الإعدادات بنجاح ✅\n\nلو غيّرت اسم الشبكة أو كلمة السر، اتصل بالشبكة الجديدة من موبايلك.'
          : '📶 الحفظ ما تمش.\nرد الراوتر:\n$resp\n\nافتح «تشخيص» وابعت سكرين شوت.');
    } catch (ex) {
      setInfo('حصلت مشكلة في الحفظ: ${client.shortErr(ex)}');
    }
  }
  @override Widget build(BuildContext context) => body('📶 إعدادات الواي فاي', [
    for (final e in fields.entries) ...[
      TextField(controller: e.value, decoration: InputDecoration(labelText: e.key)),
      const SizedBox(height: 12),
    ],
    if (fields.isNotEmpty)
      FilledButton(onPressed: _save, child: const Text('💾 حفظ إعدادات الواي فاي')),
  ]);
}

// ---- Devices ----
class DevicesPage extends SectionPage { const DevicesPage({super.key, required super.client});
  @override State<DevicesPage> createState() => _DevicesState(); }
class _DevicesState extends State<DevicesPage> with SectionState {
  List<Map<String, dynamic>> devices = [];
  final macC = TextEditingController();
  @override void initState() { super.initState(); _load(); }
  Future<void> _load() async {
    final hit = await client.tryEndpoints(RouterClient.deviceEps, ['host', 'device', 'station', 'client']);
    if (hit == null) { sectionError('📱 الأجهزة المتصلة'); return; }
    devices = findDeviceList(hit.data);
    if (devices.isEmpty) {
      setInfo('📱 الأجهزة المتصلة\n\nالرد وصل بس صيغته مش واضحة:\n\n${pretty(hit.data)}');
    } else {
      setInfo('📱 عدد الأجهزة المتصلة: ${devices.length}');
    }
  }
  Future<void> _macFilter(String mac, bool block) async {
    setState(() => loading = true);
    final eps = <String>[];
    for (final d in client.successEps.keys) { if (d.toLowerCase().contains('macfilter')) eps.add(d); }
    for (final d in client.discoveredApis) {
      if (d.toLowerCase().contains('macfilter') && !eps.contains(d)) eps.add(d);
    }
    for (final c in ['/api/ntwk/macfilter_host','/api/ntwk/mac_filter','/api/ntwk/wlan_macfilter','/api/system/macfilter']) {
      if (!eps.contains(c)) eps.add(c);
    }
    for (final ep in eps) {
      try {
        final resp = await client.writeTo(ep, {
          'MACAddress': mac, 'MacAddress': mac, 'Enable': block,
          'MacFilterEnable': block, 'FilterMode': block ? 'Blacklist' : 'Off',
        });
        if (client.writeOk(resp)) {
          setInfo('${block ? '🚫 اتحظر' : '↩️ اتلغى حظر'} $mac ✅\nعبر $ep');
          return;
        }
      } catch (ex) {
        client.diag['POST $ep'] = '❌ ${client.shortErr(ex)}';
      }
    }
    setInfo('🚫 ما قدرناش ننفذ على الراوتر من هنا.\nافتح «تشخيص» وابعت سكرين شوت من فوق.');
  }
  @override Widget build(BuildContext context) => body('📱 الأجهزة المتصلة', [
    for (final d in devices) ...[
      Card(child: ListTile(
        leading: const Icon(Icons.devices, size: 32, color: Colors.teal),
        title: Text(pick(d, ['hostname','devname','devicename','name','host']).isEmpty
            ? 'جهاز بدون اسم' : pick(d, ['hostname','devname','devicename','name','host'])),
        subtitle: Text('العنوان: ${pick(d, ['ipaddress','ip','address'])}\nMAC: ${pick(d, ['macaddress','mac','physaddress'])}'),
      )),
      if (pick(d, ['macaddress','mac','physaddress']).isNotEmpty)
        Row(children: [
          Expanded(child: FilledButton(
            style: FilledButton.styleFrom(backgroundColor: Colors.red.shade700),
            onPressed: () async {
              final mac = pick(d, ['macaddress','mac','physaddress']);
              if (await confirmDialog(context, 'حظر جهاز', 'هيتحظر الجهاز $mac من الشبكة. متأكد؟')) _macFilter(mac, true);
            },
            child: const Text('🚫 حظر'))),
          const SizedBox(width: 8),
          Expanded(child: FilledButton(
            style: FilledButton.styleFrom(backgroundColor: Colors.green.shade700),
            onPressed: () async {
              final mac = pick(d, ['macaddress','mac','physaddress']);
              if (await confirmDialog(context, 'إلغاء حظر جهاز', 'هيتلغي حظر الجهاز $mac. متأكد؟')) _macFilter(mac, false);
            },
            child: const Text('↩️ إلغاء حظر'))),
        ]),
      const SizedBox(height: 12),
    ],
    const Text('إضافة جهاز بالـ MAC (حظر/سماح يدوي)', style: TextStyle(fontSize: 17, fontWeight: FontWeight.bold)),
    const SizedBox(height: 8),
    TextField(controller: macC, decoration: const InputDecoration(hintText: 'AA:BB:CC:DD:EE:FF')),
    const SizedBox(height: 12),
    FilledButton(onPressed: () async {
      final mac = macC.text.trim();
      if (mac.isEmpty) { setInfo('اكتب الـ MAC الأول'); return; }
      if (await confirmDialog(context, 'إضافة جهاز', 'هيتضاف ويتحظر $mac. متأكد؟')) _macFilter(mac, true);
    }, child: const Text('➕ إضافة وحظر الـ MAC ده')),
  ]);
}

// ---- DSL ----
class DslPage extends SectionPage { const DslPage({super.key, required super.client});
  @override State<DslPage> createState() => _DslState(); }
class _DslState extends State<DslPage> with SectionState {
  @override void initState() { super.initState(); _load(); }
  String _rate(String v) {
    final n = double.tryParse(v);
    if (n == null) return v;
    if (n > 100000) return '${(n / 1000000).toStringAsFixed(1)} ميجا';
    if (n > 1000) return '${(n / 1000).toStringAsFixed(1)} ميجا';
    return v;
  }
  Future<void> _load() async {
    final hit = await client.tryEndpoints(RouterClient.dslEps, ['dsl', 'wan', 'line']);
    if (hit == null) { sectionError('🔌 معلومات خط DSL'); return; }
    final sb = StringBuffer('🔌 معلومات خط DSL\n\n');
    final state = findValue(hit.data, ['status','state','linkstatus','connectionstatus']);
    final down = findValue(hit.data, ['downstream','download','downrate','rxrate']);
    final up = findValue(hit.data, ['upstream','upload','uprate','txrate']);
    if (state.isNotEmpty) sb.writeln('حالة الخط: $state');
    if (down.isNotEmpty) sb.writeln('سرعة التحميل: ${_rate(down)}');
    if (up.isNotEmpty) sb.writeln('سرعة الرفع: ${_rate(up)}');
    sb.writeln('\n${pretty(hit.data)}');
    setInfo(sb.toString());
  }
  @override Widget build(BuildContext context) => body('🔌 معلومات خط DSL', const []);
}

// ---- Usage ----
class UsagePage extends SectionPage { const UsagePage({super.key, required super.client});
  @override State<UsagePage> createState() => _UsageState(); }
class _UsageState extends State<UsagePage> with SectionState {
  final usageC = TextEditingController();
  final fromC = TextEditingController();
  String _today() => DateTime.now().toIso8601String().substring(0, 10);
  @override void initState() {
    super.initState();
    fromC.text = '${DateTime.now().toIso8601String().substring(0, 7)}-01';
    _load();
  }
  void _collectTraffic(dynamic data, List<String> lines) {
    if (data is Map<String, dynamic>) {
      data.forEach((k, v) {
        final lk = k.toLowerCase();
        if ((lk.contains('byte') || lk.contains('traffic') || lk.contains('total')) && v is num) {
          if (v > 0) lines.add('${arabicLabel(k)}: ${(v / 1000000000).toStringAsFixed(2)} جيجا');
        } else { _collectTraffic(v, lines); }
      });
    } else if (data is List) {
      for (final e in data) _collectTraffic(e, lines);
    }
  }
  void _collectTotals(dynamic data, List<double> out) {
    if (data is Map<String, dynamic>) {
      data.forEach((k, v) {
        final lk = k.toLowerCase();
        if ((lk.contains('byte') || lk.contains('traffic') || lk.contains('total')) && v is num && v > 0) {
          out.add(v.toDouble());
        } else { _collectTotals(v, out); }
      });
    } else if (data is List) {
      for (final e in data) _collectTotals(e, out);
    }
  }
  Future<String> _dailyDelta(dynamic data) async {
    final totals = <double>[];
    _collectTotals(data, totals);
    if (totals.isEmpty) return '';
    final totalGb = totals.reduce(max) / 1000000000;
    final p = await SharedPreferences.getInstance();
    final baseKey = 'router_base_${_today()}';
    if (!p.containsKey(baseKey)) {
      await p.setString(baseKey, '$totalGb');
      return '\n📅 بداية تتبع النهاردة من دلوقتي، افتح القسم تاني بعد شوية عشان تشوف استهلاك اليوم.\n';
    }
    final baseGb = double.tryParse(p.getString(baseKey) ?? '0') ?? 0;
    final todayGb = max(0.0, totalGb - baseGb);
    await p.setString('usage_${_today()}', todayGb.toStringAsFixed(3));
    return '\n📅 استهلاك النهاردة لحد دلوقتي: ${todayGb.toStringAsFixed(2)} جيجا (من عداد الراوتر)\n';
  }
  Future<String> _usageFrom(String from) async {
    final p = await SharedPreferences.getInstance();
    var sum = 0.0; var days = 0;
    for (final key in p.getKeys()) {
      if (key.startsWith('usage_') && key.substring(6).compareTo(from) >= 0) {
        final v = double.tryParse('${p.get(key)}');
        if (v != null) { sum += v; days++; }
      }
    }
    if (days == 0) return 'ما فيش استهلاك مسجل من التاريخ ده.';
    return 'المسجل: ${sum.toStringAsFixed(2)} جيجا في $days يوم.';
  }
  Future<void> _load() async {
    final hit = await client.tryEndpoints(RouterClient.trafficEps, ['traffic', 'statistic', 'flow', 'wan']);
    final sb = StringBuffer('📊 الاستهلاك\n\n');
    var shown = false;
    if (hit != null) {
      final lines = <String>[];
      _collectTraffic(hit.data, lines);
      if (lines.isNotEmpty) { sb.writeln(lines.join('\n')); shown = true; }
    }
    if (shown) sb.write(await _dailyDelta(hit!.data));
    if (!shown) sb.writeln('الراوتر مش بيبعت الاستهلاك من هنا، فتقدر تسجله يدويًا تحت.');
    sb.writeln('\nالشهر ده: ${await _usageFrom('${_today().substring(0, 7)}-01')}');
    setInfo(sb.toString());
  }
  @override Widget build(BuildContext context) => body('📊 الاستهلاك', [
    const Text('استهلاك النهاردة بالجيجا (يدوي)', style: TextStyle(fontSize: 17, fontWeight: FontWeight.bold)),
    const SizedBox(height: 8),
    TextField(controller: usageC, keyboardType: const TextInputType.numberWithOptions(decimal: true)),
    const SizedBox(height: 12),
    FilledButton(onPressed: () async {
      final gb = double.tryParse(usageC.text.trim());
      if (gb == null) { setInfo('اكتب رقم صحيح بالجيجا، زي 2.5'); return; }
      final p = await SharedPreferences.getInstance();
      await p.setString('usage_${_today()}', '$gb');
      usageC.clear();
      setInfo('📊 الاستهلاك\n\nاتسجل استهلاك النهاردة: $gb جيجا ✅\n\nالشهر ده: ${await _usageFrom('${_today().substring(0, 7)}-01')}');
    }, child: const Text('حفظ استهلاك النهاردة')),
    const SizedBox(height: 20),
    const Text('الاستهلاك من تاريخ (سنة-شهر-يوم)', style: TextStyle(fontSize: 17, fontWeight: FontWeight.bold)),
    const SizedBox(height: 8),
    TextField(controller: fromC),
    const SizedBox(height: 12),
    FilledButton(onPressed: () async {
      final from = fromC.text.trim();
      setInfo('📊 الاستهلاك من $from\n\n${await _usageFrom(from)}\n\nالشهر ده: ${await _usageFrom('${_today().substring(0, 7)}-01')}');
    }, child: const Text('احسب من التاريخ ده')),
  ]);
}

// ---- DNS ----
class DnsPage extends SectionPage { const DnsPage({super.key, required super.client});
  @override State<DnsPage> createState() => _DnsState(); }
class _DnsState extends State<DnsPage> with SectionState {
  @override void initState() { super.initState(); _load(); }
  Future<void> _load() async {
    final hit = await client.tryEndpoints(RouterClient.dnsEps, ['dns', 'dhcp']);
    if (hit != null && hit.obj != null) {
      client.dnsEp = hit.ep;
      client.dnsObj = hit.obj;
      final all = <Map<String, dynamic>>[];
      collectObjects(hit.data, all);
      for (final o in all) { if (findKey(o, ['dns']) != null) { client.dnsObj = o; break; } }
      setInfo('🛡️ إعدادات DNS الحالية\n\n${pretty(client.dnsObj)}\nاختار نوع DNS من الأزرار تحت.');
    } else {
      // DNS section always opens with its buttons, even if reading current
      // settings failed; applying will explain if no endpoint is available.
      client.dnsEp = null; client.dnsObj = null;
      setInfo('🛡️ DNS وحجب المواقع\n\nما قدرناش نقرأ إعدادات DNS الحالية من الراوتر، '
          'بس تقدر تختار نوع DNS من الأزرار تحت وهنحاول نطبقه.\n'
          'لو التطبيق ما تمش، افتح «التشخيص» وابعت سكرين شوت من فوق.');
    }
  }
  Future<void> _apply(String primary, String secondary) async {
    if (client.dnsEp == null || client.dnsObj == null) {
      // One more read attempt (successful endpoints first) before giving up.
      setState(() => loading = true);
      await _load();
      if (client.dnsEp == null || client.dnsObj == null) {
        setInfo('🛡️ مش لاقي خدمة DNS شغالة في الراوتر دلوقتي ❌\n'
            'الأزرار موجودة وتقدر تجرب تاني، ولو فضلت كده افتح «التشخيص» وابعت سكرين شوت من فوق.');
        return;
      }
    }
    setState(() => loading = true);
    try {
      final data = Map<String, dynamic>.from(client.dnsObj!);
      final pKey = findKey(data, ['primarydns','dnsprimary','dns1','dnsserver1','dns']);
      final sKey = findKey(data, ['secondarydns','dnssecondary','dns2','dnsserver2']);
      if (pKey == null) {
        setInfo('🛡️ الحقول اللي رد بيها الراوتر:\n\n${pretty(client.dnsObj)}');
        return;
      }
      data[pKey] = primary;
      if (sKey != null) data[sKey] = secondary;
      final enKey = findKey(data, ['dnsenable','usedns','dnsmanual','manualdns']);
      if (enKey != null && data[enKey] is bool) data[enKey] = primary.isNotEmpty;
      final resp = await client.writeTo(client.dnsEp!, data);
      setInfo(client.writeOk(resp)
          ? '🛡️ اتغير DNS بنجاح ✅\nالجديد: ${primary.isEmpty ? 'تلقائي من الشركة' : '$primary / $secondary'}'
          : '🛡️ التغيير ما تمش.\nرد الراوتر:\n$resp\n\nافتح «تشخيص» وابعت سكرين شوت.');
    } catch (ex) {
      setInfo('حصلت مشكلة في تغيير DNS: ${client.shortErr(ex)}');
    }
  }
  Widget _btn(String text, String p, String s) => Padding(
    padding: const EdgeInsets.only(bottom: 12),
    child: FilledButton(
      style: FilledButton.styleFrom(backgroundColor: Colors.indigo.shade800),
      onPressed: () async {
        if (await confirmDialog(context, 'تغيير DNS',
            'هيتغير DNS الراوتر إلى: ${p.isEmpty ? 'تلقائي' : p}\nالأجهزة ممكن تحتاج تفصل وتتصل تاني. متأكد؟')) {
          _apply(p, s);
        }
      },
      child: Text(text)),
  );
  @override Widget build(BuildContext context) => body('🛡️ DNS وحجب المواقع', [
    _btn('🚫 حجب المواقع الإباحية (CleanBrowsing)', '185.228.168.168', '185.228.169.168'),
    _btn('🚫 حجب إباحي + أمان (Family Filter)', '185.228.168.10', '185.228.169.10'),
    _btn('Google DNS (8.8.8.8)', '8.8.8.8', '8.8.4.4'),
    _btn('Cloudflare DNS (1.1.1.1)', '1.1.1.1', '1.0.0.1'),
    _btn('تلقائي من الشركة', '', ''),
  ]);
}

// ---- Router info ----
class InfoPage extends SectionPage { const InfoPage({super.key, required super.client});
  @override State<InfoPage> createState() => _InfoState(); }
class _InfoState extends State<InfoPage> with SectionState {
  @override void initState() { super.initState(); _load(); }
  Future<void> _load() async {
    if (client.cachedDev == null || client.cachedLan == null) await client.probeKnownGood();
    final dev = client.cachedDev, lan = client.cachedLan;
    if (dev == null || lan == null) {
      setInfo('حصلت مشكلة وأنا بجيب البيانات:\ndeviceinfo: ${client.knownDev}\nlan_host: ${client.knownLan}');
      return;
    }
    final sb = StringBuffer('📶 بيانات الراوتر\n');
    sb.writeln('الموديل: ${dev['DeviceName'] ?? '-'}');
    sb.writeln('إصدار النظام: ${dev['SoftwareVersion'] ?? '-'}');
    final up = (dev['UpTime'] as num?)?.toInt() ?? 0;
    if (up > 0) sb.writeln('شغال من: ${up ~/ 86400} يوم و${(up % 86400) ~/ 3600} ساعة');
    sb.writeln('\n🏠 الشبكة المحلية');
    void field(String name, String key) {
      final v = '${lan[key] ?? ''}';
      if (v.isNotEmpty) sb.writeln('$name: $v');
    }
    field('اسم الجهاز', 'DevName');
    final ip = '${lan['FristIP'] ?? lan['FirstIP'] ?? ''}';
    if (ip.isNotEmpty) sb.writeln('عنوان الراوتر: $ip');
    field('قناع الشبكة', 'FirstMac');
    field('اسم الشبكة المحلية', 'DomainName');
    field('العنوان الفيزيائي MAC', 'MACAddress');
    setInfo(sb.toString());
  }
  @override Widget build(BuildContext context) => body('📶 بيانات الراوتر', const []);
}

// ---- Reboot ----
class RebootPage extends SectionPage { const RebootPage({super.key, required super.client});
  @override State<RebootPage> createState() => _RebootState(); }
class _RebootState extends State<RebootPage> with SectionState {
  @override void initState() { super.initState(); loading = false; info = 'إعادة تشغيل الراوتر هتفصل النت دقايق لحد ما يرجع يشتغل.'; }
  Future<void> _reboot() async {
    if (!await confirmDialog(context, 'إعادة تشغيل الراوتر',
        'النت هيفصل دقايق لحد ما الراوتر يرجع يشتغل. متأكد؟')) return;
    setState(() => loading = true);
    final eps = <String>[...RouterClient.rebootEps];
    for (final d in client.discoveredApis) {
      final low = d.toLowerCase();
      if ((low.contains('reboot') || low.contains('restart')) && !eps.contains(d)) eps.add(d);
    }
    for (final ep in eps) {
      try {
        final resp = await client.writeTo(ep, {});
        if (client.writeOk(resp)) {
          client.loggedIn = false;
          setInfo('🔄 الراوتر بيعيد تشغيله دلوقتي.\nاستنى 2-3 دقايق، واتأكد إنك اتصلت بالواي فاي، وبعدين ارجع وادخل تاني.');
          return;
        }
      } catch (ex) {
        client.diag['POST $ep'] = '❌ ${client.shortErr(ex)}';
      }
    }
    setInfo('🔄 إعادة التشغيل ما تمتش من هنا.\nافتح «تشخيص» وابعت سكرين شوت من فوق.');
  }
  @override Widget build(BuildContext context) => body('🔄 إعادة تشغيل الراوتر', [
    FilledButton(
      style: FilledButton.styleFrom(backgroundColor: Colors.red.shade700),
      onPressed: _reboot, child: const Text('🔄 إعادة تشغيل الراوتر')),
  ]);
}

// ---- Diagnostics: successful endpoints first ----
class DiagPage extends SectionPage { const DiagPage({super.key, required super.client});
  @override State<DiagPage> createState() => _DiagState(); }
class _DiagState extends State<DiagPage> with SectionState {
  @override void initState() { super.initState(); _build(); }
  void _build() {
    final sb = StringBuffer('🩺 تشخيص الاتصال بالراوتر\n\n');
    sb.writeln('✅ المسارات الناجحة (${client.successEps.length}):');
    if (client.successEps.isEmpty) sb.writeln('— لسه ما فيش مسارات ناجحة');
    client.successEps.forEach((k, v) => sb.writeln('• $k\n   $v'));
    sb.writeln('\nعنوان الراوتر: ${client.base}');
    sb.writeln('حالة الدخول: ${client.loggedIn ? 'داخل ✅' : 'مش داخل'}');
    sb.writeln('الكوكي: ${client.cookie.isEmpty ? 'مش موجود ❌' : 'موجود ✅ طوله ${client.cookie.length}، أسماؤه: ${client.cookieJar.keys.toList()}'}');
    sb.writeln('deviceinfo: ${client.knownDev}');
    sb.writeln('lan_host: ${client.knownLan}');
    sb.writeln('\nobjNames المستخرجة (${client.objNames.length}):');
    for (final o in client.objNames) sb.writeln('• $o');
    sb.writeln('\nالملفات اللي اتجابت (${client.fetchedFiles.length}):');
    for (final f in client.fetchedFiles) sb.writeln('• $f');
    sb.writeln('\nمسارات API المكتشفة من ملفات الواجهة (${client.discoveredApis.length}):');
    if (client.discoveredApis.isEmpty) sb.writeln('— لسه ما اكتشفناش حاجة');
    for (final a in client.discoveredApis) sb.writeln('• $a');
    sb.writeln('\nنتائج تجربة المسارات:');
    if (client.diag.isEmpty) sb.writeln('— لسه ما جربناش حاجة');
    client.diag.forEach((k, v) => sb.writeln('• $k\n   $v'));
    sb.writeln('\nلو قسم مش شغال، ابعت سكرين شوت من الصفحة دي.');
    info = sb.toString();
    loading = false;
  }
  @override Widget build(BuildContext context) => body('🩺 تشخيص', [
    FilledButton(onPressed: () => setState(_build), child: const Text('تحديث التشخيص')),
  ]);
}

// ---- Theme settings ----
class ThemePage extends StatelessWidget {
  const ThemePage({super.key});
  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('الإعدادات')),
      body: ValueListenableBuilder<ThemeMode>(
        valueListenable: themeMode,
        builder: (_, mode, __) => ListView(padding: const EdgeInsets.all(16), children: [
          const Text('شكل التطبيق', style: TextStyle(fontSize: 22, fontWeight: FontWeight.bold)),
          const SizedBox(height: 6),
          const Text('اختار الثيم اللي يريح عينك، وهنفتكره المرة الجاية.',
              style: TextStyle(color: brown)),
          const SizedBox(height: 16),
          for (final (m, icon, title, sub) in <(ThemeMode, IconData, String, String)>[
            (ThemeMode.light, Icons.light_mode_outlined, 'فاتح', 'كريمي وبني وذهبي'),
            (ThemeMode.dark, Icons.dark_mode_outlined, 'مظلم', 'بني غامق وذهبي'),
            (ThemeMode.system, Icons.phone_android_outlined, 'حسب الجهاز', 'يتبع إعدادات موبايلك'),
          ]) ...[
            Card(child: RadioListTile<ThemeMode>(
              value: m, groupValue: mode, activeColor: gold,
              onChanged: (v) { if (v != null) setTheme(v); },
              secondary: Container(width: 48, height: 48,
                decoration: const BoxDecoration(color: goldSoft, shape: BoxShape.circle),
                child: Icon(icon, color: brownDark)),
              title: Text(title, style: const TextStyle(fontSize: 18, fontWeight: FontWeight.bold)),
              subtitle: Text(sub),
            )),
            const SizedBox(height: 12),
          ],
        ]),
      ),
    );
  }
}

// ---- Speed test (in-app, Cloudflare endpoints) ----
class SpeedPage extends SectionPage { const SpeedPage({super.key, required super.client});
  @override State<SpeedPage> createState() => _SpeedState(); }
class _SpeedState extends State<SpeedPage> with SectionState {
  String ping = '—', down = '—', up = '—';
  bool running = false;
  @override void initState() { super.initState(); loading = false; }

  Future<int> _timed(Future<void> Function() fn) async {
    final sw = Stopwatch()..start();
    await fn();
    return sw.elapsedMilliseconds;
  }

  Future<void> _run() async {
    setState(() { running = true; ping = down = up = '...'; });
    final http = HttpClient();
    try {
      // Ping: router round-trip (local, no internet needed)
      final pings = <int>[];
      for (var i = 0; i < 3; i++) {
        pings.add(await _timed(() async {
          await client.http('GET', '/api/system/heartbeat', timeoutSec: 5);
        }));
      }
      pings.sort();
      if (mounted) setState(() => ping = '${pings[1]} مللي ثانية');
      // Download: 10 MB from Cloudflare
      var bytes = 0;
      final dms = await _timed(() async {
        final req = await http.getUrl(Uri.parse('https://speed.cloudflare.com/__down?bytes=10000000'));
        final resp = await req.close();
        await for (final chunk in resp) { bytes += chunk.length; }
      });
      if (mounted) setState(() => down = '${(bytes * 8 / (dms / 1000) / 1e6).toStringAsFixed(1)} ميجابت/ث');
      // Upload: 2 MB to Cloudflare
      final payload = List<int>.filled(2000000, 65);
      final ums = await _timed(() async {
        final req = await http.postUrl(Uri.parse('https://speed.cloudflare.com/__up'));
        req.contentLength = payload.length;
        req.add(payload);
        final resp = await req.close();
        await resp.drain<void>();
      });
      if (mounted) setState(() => up = '${(payload.length * 8 / (ums / 1000) / 1e6).toStringAsFixed(1)} ميجابت/ث');
    } catch (ex) {
      if (mounted) setState(() => info = '⚠️ الاختبار ما كملش: ${client.shortErr(ex)}');
    } finally {
      http.close(force: true);
      if (mounted) setState(() => running = false);
    }
  }

  Widget _result(IconData icon, String title, String value) => Card(
    child: Padding(padding: const EdgeInsets.all(18), child: Row(children: [
      Container(width: 56, height: 56,
        decoration: const BoxDecoration(color: goldSoft, shape: BoxShape.circle),
        child: Icon(icon, size: 30, color: brownDark)),
      const SizedBox(width: 16),
      Expanded(child: Text(title, style: const TextStyle(fontSize: 18, fontWeight: FontWeight.bold))),
      Text(value, style: const TextStyle(fontSize: 18, fontWeight: FontWeight.bold, color: brown)),
    ])));

  @override
  Widget build(BuildContext context) => body('🚀 اختبار سرعة الشبكة', [
        _result(Icons.network_ping_outlined, 'البينج (للراوتر)', ping),
        const SizedBox(height: 12),
        _result(Icons.download_outlined, 'سرعة التنزيل', down),
        const SizedBox(height: 12),
        _result(Icons.upload_outlined, 'سرعة الرفع', up),
        const SizedBox(height: 20),
        FilledButton.icon(
          onPressed: running ? null : _run,
          icon: running
              ? const SizedBox(width: 20, height: 20, child: CircularProgressIndicator(strokeWidth: 2, color: Colors.white))
              : const Icon(Icons.play_arrow),
          label: Text(running ? 'جاري الاختبار...' : 'ابدأ الاختبار')),
        const SizedBox(height: 12),
        const Text('البينج بيقيس سرعة الرد من راوترك، والتنزيل والرفع بيقيسوا سرعة النت الفعلية.',
            textAlign: TextAlign.center, style: TextStyle(color: brown)),
      ]);
}
