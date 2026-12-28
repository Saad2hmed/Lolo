import 'dart:async';
import 'dart:convert';
import 'dart:io';
import 'dart:math';
import 'package:flutter/material.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'package:flutter_secure_storage/flutter_secure_storage.dart';
import 'package:local_auth/local_auth.dart';
import 'package:url_launcher/url_launcher.dart';
import 'package:qr_flutter/qr_flutter.dart';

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
  final scheme = ColorScheme.fromSeed(
      seedColor: brown,
      brightness: b,
      surface: dark ? const Color(0xFF1E1611) : cream,
      primary: brown,
      secondary: gold);
  return ThemeData(
    useMaterial3: true,
    colorScheme: scheme,
    scaffoldBackgroundColor: scheme.surface,
    appBarTheme: const AppBarTheme(
        backgroundColor: brownDark,
        foregroundColor: Colors.white,
        centerTitle: true,
        elevation: 0,
        titleTextStyle: TextStyle(
            fontSize: 20, fontWeight: FontWeight.bold, color: Colors.white)),
    cardTheme: CardThemeData(
        elevation: 2,
        color: dark ? const Color(0xFF2A1E17) : Colors.white,
        shadowColor: brown.withValues(alpha: 0.15),
        shape: RoundedRectangleBorder(
            borderRadius: BorderRadius.circular(24),
            side: BorderSide(color: dark ? brown : goldSoft, width: 1))),
    filledButtonTheme: FilledButtonThemeData(
        style: FilledButton.styleFrom(
            backgroundColor: brown,
            foregroundColor: Colors.white,
            minimumSize: const Size.fromHeight(56),
            textStyle:
                const TextStyle(fontSize: 18, fontWeight: FontWeight.bold),
            shape: RoundedRectangleBorder(
                borderRadius: BorderRadius.circular(16)))),
    inputDecorationTheme: InputDecorationTheme(
        filled: true,
        fillColor: dark ? const Color(0xFF241A14) : const Color(0xFFFFFBF4),
        labelStyle: TextStyle(
            color: dark ? goldSoft : brownDark,
            fontSize: 16,
            fontWeight: FontWeight.w600),
        hintStyle: TextStyle(color: dark ? const Color(0xFFCBB9A6) : brown),
        enabledBorder: OutlineInputBorder(
            borderRadius: BorderRadius.circular(14),
            borderSide: BorderSide(color: dark ? brown : gold, width: 1.2)),
        focusedBorder: OutlineInputBorder(
            borderRadius: BorderRadius.circular(14),
            borderSide: const BorderSide(color: gold, width: 2)),
        border: OutlineInputBorder(
            borderRadius: BorderRadius.circular(14),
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
        home: const Directionality(
            textDirection: TextDirection.rtl, child: HomePage()),
      ),
    );
  }
}

// ---------------- Router client (ported from the Java version) ----------------

class Hit {
  final String ep;
  final dynamic data;
  Hit(this.ep, this.data);
  Map<String, dynamic>? get obj => firstObject(data);
}

Map<String, dynamic>? firstObject(dynamic data) {
  if (data is Map<String, dynamic>) return data;
  if (data is List) {
    for (final e in data) {
      if (e is Map<String, dynamic>) return e;
    }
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
  String get cookie =>
      cookieJar.entries.map((e) => '${e.key}=${e.value}').join('; ');
  final Map<String, String> diag = {};
  final Map<String, List<String>> wifiKeysByRoute =
      {}; // route -> field names only, never values
  final Map<String, String> successEps = {};
  final Set<String> failedEps = {}; // skip known-bad paths on repeat loads
  final Map<String, Hit> hitCache = {};
  final Set<String> objNames = {};
  final Set<String> discoveredApis = {};
  final Map<String, String> discoveredSource = {};
  final List<String> fetchedFiles = [];
  Map<String, dynamic>? cachedDev, cachedLan;
  String knownDev = 'لسه ما اتجربش', knownLan = 'لسه ما اتجربش';
  String lastHttpDiag = '';
  String? wifiEp, dnsEp;
  // Wi-Fi reply cache (route -> parsed data) so the section renders
  // instantly on reopen and refreshes in the background.
  final Map<String, dynamic> wifiCache = {};
  bool wifiDeepTried = false;
  Map<String, dynamic>? wifiObj, dnsObj;

  // Real route map for the DG8045 (WE firmware), confirmed on Saad's router.
  // Sections bind to these only; anything else must come from the router's
  // own interface files (deep discovery in Diagnostics), never from guessing
  // candidate paths, which only produced 404 noise and slow loads.
  static const confirmedEps = <String, String>{
    'الشبكة المحلية': '/api/ntwk/lan_host',
    'الأجهزة المتصلة': '/api/system/HostInfo',
    'الواي فاي': '/api/ntwk/wlaneffect/',
    'نبض الاتصال': '/api/system/heartbeat',
    'سجل الدخول': '/api/system/loginfo',
  };
  // wlaneffect only returns {haseffective} on this firmware (confirmed in
  // Saad's diagnostics), so real Wi-Fi services extracted from the router
  // interface (wizard_wifi, wlan, wlan_access) are tried first, with and
  // without trailing slash; wlaneffect stays last as a liveness check.
  static const wifiEps = [
    '/api/system/wizard_wifi',
    '/api/system/wizard_wifi/',
    '/api/ntwk/wlan',
    '/api/ntwk/wlan/',
    '/api/ntwk/wlan_access',
    '/api/ntwk/wlan_access/',
    '/api/ntwk/wlan_wds',
    '/api/ntwk/wlaneffect/',
    '/api/ntwk/wlaneffect'
  ];
  static const deviceEps = ['/api/system/HostInfo'];
  // No confirmed route yet: these sections use only paths extracted from the
  // router interface files, so they stay empty until deep discovery finds one.
  static const dslEps = <String>[];
  static const trafficEps = <String>[];
  // DNS and reboot already work on Saad's router with these routes:
  // keep them exactly as they were, do not "clean" them away.
  static const dnsEps = [
    '/api/ntwk/dns',
    '/api/ntwk/dhcp_server',
    '/api/ntwk/dhcp',
    '/api/ntwk/lan_dns',
    '/api/ntwk/dns_server',
    '/api/system/dns'
  ];
  static const rebootEps = [
    '/api/system/reboot',
    '/api/system/restart',
    '/api/ntwk/reboot',
    '/api/system/device_reboot',
    '/api/system/reset'
  ];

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

  Future<String> http(String method, String path,
      {String? body, String? ctype, int timeoutSec = 10}) async {
    final client = _client();
    try {
      final req = await client
          .openUrl(method, Uri.parse(base + path))
          .timeout(Duration(seconds: timeoutSec));
      req.persistentConnection = false;
      req.headers.set('Connection', 'close');
      req.headers.set('User-Agent',
          'Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 Chrome/120 Mobile Safari/537.36');
      req.headers.set('Referer', '$base/html/advance.html');
      req.headers
          .set('Accept', 'application/json, text/javascript, */*; q=0.01');
      req.headers.set('Accept-Language', 'ar,en;q=0.8');
      if (path.contains('/api/'))
        req.headers.set('X-Requested-With', 'XMLHttpRequest');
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
          if (val.isNotEmpty && val.toLowerCase() != 'deleted')
            cookieJar[name] = val;
        }
      }
      final bytes = await resp.fold<List<int>>(
          [], (a, b) => a..addAll(b)).timeout(Duration(seconds: timeoutSec));
      var data = bytes;
      if (data.length > 2 && data[0] == 0x1F && data[1] == 0x8B) {
        try {
          data = gzip.decode(data);
        } catch (_) {}
      }
      final text = utf8.decode(data, allowMalformed: true);
      final snippet = text.replaceAll(RegExp(r'\s+'), ' ').trim();
      lastHttpDiag =
          'حالة ${resp.statusCode}، نوع ${resp.headers.contentType ?? '؟'}، '
          'طول ${text.length}، أوله: ${snippet.length > 100 ? snippet.substring(0, 100) : snippet}';
      if (resp.statusCode >= 400)
        throw Exception('الراوتر رد بخطأ ${resp.statusCode}');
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
      var v = 0;
      while (v == 0) {
        v = rnd.nextInt(256);
      }
      return v;
    });
    final em = <int>[0, 2, ...ps, 0, ...msg];
    var m = BigInt.zero;
    for (final b in em) {
      m = (m << 8) | BigInt.from(b);
    }
    final c = m.modPow(e, n);
    return c.toRadixString(16).padLeft(nHex.length, '0');
  }

  Map<String, dynamic> unwrap(String resp) {
    final a = resp.indexOf('{'), b = resp.lastIndexOf('}');
    if (a < 0 || b < a)
      throw Exception('رد غير مفهوم من الراوتر [$lastHttpDiag]');
    return jsonDecode(resp.substring(a, b + 1)) as Map<String, dynamic>;
  }

  dynamic parseAny(String resp) {
    final a = resp.indexOf('{'), b = resp.lastIndexOf('}');
    final c = resp.indexOf('['), d = resp.lastIndexOf(']');
    try {
      if (c >= 0 && (a < 0 || c < a) && d > c)
        return jsonDecode(resp.substring(c, d + 1));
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
      sessionUser = user;
      sessionPass = pass;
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

  bool _isStub(dynamic data) =>
      data is Map && data.length <= 1 && data.containsKey('haseffective');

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
        'data': {
          'UserName': sessionUser,
          'Password': rsaEncrypt(sessionPass, n, e)
        },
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
    } finally {
      _relogging = false;
    }
  }

  void extractApis(String text, [String source = '']) {
    void add(String path) {
      var p = path.trim();
      while (p.endsWith('.') || p.endsWith('-') || p.endsWith('/')) {
        p = p.substring(0, p.length - 1);
      }
      if (!p.startsWith('/')) p = '/$p';
      // Language-bundle keys (Menu.wlan, wlan.enc.mode...) and doubled
      // prefixes are not services; they flooded discovery with 200 junk
      // routes and pushed the real ones out of the probe cap.
      final seg = p.split('/');
      if (p.contains('//') ||
          seg.any((x) => x.contains('.') && !x.endsWith('.js'))) return;
      if (p.length > 5 && !p.contains('..')) {
        discoveredApis.add(p);
        if (source.isNotEmpty) discoveredSource.putIfAbsent(p, () => source);
      }
    }

    // Full API paths written in the interface code.
    for (final m in RegExp(r'/?api/[a-zA-Z0-9_/.-]+').allMatches(text)) {
      add(m.group(0)!);
    }
    // Service names the Ember views pass around, e.g. objName: "ntwk/wlan..."
    for (final m in RegExp(
            r"""(?:objName|objectName|serviceName|dataName|modelName|apiName|url|path)\s*[:=]\s*['"]([a-zA-Z0-9_/.-]+)['"]""")
        .allMatches(text)) {
      final name = m.group(1)!;
      objNames.add(name);
      if (name.contains('/')) {
        add(name.startsWith('api/') ? name : '/api/$name');
      }
    }
    // Any quoted wlan/wifi/ssid service-ish string, with or without prefix.
    for (final m in RegExp(
            r"""['"]([a-zA-Z0-9_/.-]*(?:wlan|wifi|ssid)[a-zA-Z0-9_/.-]*)['"]""")
        .allMatches(text)) {
      final name = m.group(1)!;
      if (name.contains('.js') || name.contains('.html') || name.length < 4)
        continue;
      if (name.contains('/')) {
        add(name.startsWith('api/') ? name : '/api/$name');
      } else {
        add('/api/ntwk/$name');
      }
    }
    // Bare "prefix/name" service strings.
    for (final m in RegExp(
            r"""['"]((?:ntwk|system|language|voice|app|device|wan|lan|wlan|dsl|dns|dhcp)/[a-zA-Z0-9_.-]+)['"]""")
        .allMatches(text)) {
      add('/api/${m.group(1)}');
    }
  }

  Future<void> discoverApis({bool force = false}) async {
    if (discoveryDone && !force) return;
    discoveryDone = true;
    if (force) fetchedFiles.clear(); // a forced deep scan must refetch
    try {
      final queue = <String>{
        '/html/wlan_setup_view.js',
        '/html/wlan_access_view.js',
        '/html/wlan_wds_view.js',
        '/html/wlan_basic_view.js',
        '/html/wlan_advance_view.js',
        '/html/wlan_security_view.js',
        '/html/wifi_setup_view.js',
        '/html/wlan_view.js',
        '/html/advance.html',
        '/',
        '/js/menu.js',
        '/js/customer.js',
        '/js/exember.js',
        '/html/wizard/wizard.html',
        '/html/landevices_view.js',
        '/html/lan_setup_view.js',
        '/html/parent_control_view.js',
        '/html/network_security_view.js',
        '/html/network_service_view.js',
        '/html/device_info_view.js',
        '/html/device_mngt_view.js',
        '/html/diagnose_overview_view.js',
        '/html/diagnose_view.js',
        '/html/wan_setup_view.js',
        '/html/wanuplinkmode_view.js',
        '/html/bridge_view.js',
        '/html/nat_view.js',
        '/html/route_view.js',
        '/html/vpn_view.js',
        '/html/grefon_view.js',
        '/html/file_services_view.js',
        '/html/user_account_view.js',
        '/html/log_view.js',
        '/html/cwmp_view.js',
        // Real view code is served concatenated via atpscriptall_; the
        // bare *_view.js paths return the 8630-byte login shell.
        '/atpscriptall_/html/wlan_setup_view.js/html/wlan_access_view.js/html/landevices_view.js/html/network_security_view.js/html/device_mngt_view.js/html/diagnose_view.js/html/wan_setup_view.js',
        '/lib/cat_liblayout.js.jgz',
        '/js/wizard.js',
        '/js/device_info.js'
      };
      final seen = <String>{};
      // Fetch interface files in parallel batches with short timeouts;
      // sequential fetching of up to 40 files was the main slowdown.
      while (queue.isNotEmpty && fetchedFiles.length < 40) {
        final batch = <String>[];
        while (queue.isNotEmpty && batch.length < 6) {
          final path = queue.first;
          queue.remove(path);
          if (!seen.add(path)) continue;
          final low = path.toLowerCase();
          if (low.contains('jquery') ||
              low.contains('html5') ||
              low.endsWith('json.js') ||
              low.endsWith('.css') ||
              low.endsWith('.png') ||
              low.endsWith('.jpg')) continue;
          batch.add(path);
        }
        if (batch.isEmpty) break;
        final results = await Future.wait(batch.map((path) async {
          try {
            return (path, await http('GET', path, timeoutSec: 3));
          } catch (_) {
            return (path, null);
          }
        }));
        for (final (path, code) in results) {
          if (code == null) continue;
          fetchedFiles.add('$path (${code.length})');
          // Login shell (csrf metas, no view code): extracting from it
          // only invents junk routes, so skip it and say so.
          if (path != '/' &&
              code.contains('csrf_param') &&
              code.length < 12000) {
            diag['ملف $path'] = '⚠️ صفحة دخول/هيكل، مش كود واجهة';
            continue;
          }
          extractApis(code, path);
          for (final m in RegExp(
                  r'''(?:src|href)="([^"]+)"|['"](/?(?:html|js|lang|lib)/[a-zA-Z0-9_/.-]+)['"]''')
              .allMatches(code)) {
            var ref = m.group(1) ?? m.group(2);
            if (ref == null) continue;
            final q = ref.indexOf('?');
            if (q > 0) ref = ref.substring(0, q);
            if (!ref.startsWith('/')) ref = '/$ref';
            final rl = ref.toLowerCase();
            if ((rl.endsWith('.js') ||
                    rl.endsWith('.html') ||
                    rl.endsWith('.htm') ||
                    rl.endsWith('.jgz')) &&
                !seen.contains(ref)) queue.add(ref);
          }
        }
      }
      // Only names that already carry their service prefix become routes;
      // a bare name is kept for diagnostics, not turned into guessed paths.
      for (final name in objNames) {
        if (name.contains('/')) {
          discoveredApis.add(name.startsWith('api/') ? '/$name' : '/api/$name');
        }
      }
      diag['اكتشاف API من ملفات الواجهة'] =
          'ملفات: ${fetchedFiles.length}، objName: ${objNames.length}، مسارات: ${discoveredApis.length}';
      // No mass probing: sections try only discovered routes that match
      // their own keywords, so diagnostics stays free of 404 noise.
    } catch (_) {}
  }

  String shortErr(Object ex) {
    if (ex is TimeoutException)
      return 'الراوتر ما ردش في الوقت المناسب، جرّب تاني';
    if (ex is HandshakeException) return 'مشكلة في الاتصال الآمن بالراوتر';
    if (ex is SocketException) return 'مش قادر أوصل للراوتر على الشبكة';
    var m = ex.toString().replaceFirst('Exception: ', '');
    return m.length > 220 ? m.substring(0, 220) : m;
  }

  /// Confirmed route first (cached), then only routes extracted from the
  /// router's own interface files that match this section. Sequential and
  /// capped, so a section never hammers the router with guessed paths.
  /// Deep discovery runs once, lazily, when nothing known works.
  Future<Hit?> tryEndpoints(
      List<String> candidates, List<String> keywords) async {
    final key = candidates.isNotEmpty ? candidates.first : keywords.join('|');
    final cached = hitCache[key];
    if (cached != null) {
      try {
        final resp = await http('GET', cached.ep, timeoutSec: 6);
        final data = parseAny(resp);
        if (data != null && !isError(data)) return Hit(cached.ep, data);
      } catch (_) {
        hitCache.remove(key);
      }
    }
    for (var attempt = 0; attempt < 3; attempt++) {
      final eps = <String>[];
      void addFrom(Iterable<String> src) {
        for (final d in src) {
          final low = d.toLowerCase();
          if (keywords.any(low.contains) &&
              !eps.contains(d) &&
              !failedEps.contains(d)) eps.add(d);
        }
      }

      // Confirmed routes are never blacklisted: a transient failure (or an
      // expired session) must not block deep-scan retries forever.
      for (final c in candidates) {
        if (!eps.contains(c)) eps.add(c);
      }
      addFrom(successEps.keys);
      addFrom(discoveredApis);
      for (final ep in eps.take(8)) {
        if (ep.contains('logout') ||
            ep.contains('user_login') ||
            ep.contains('usbdevice')) continue;
        try {
          final resp = await http('GET', ep, timeoutSec: 5);
          var data = parseAny(resp);
          if (data == null || isError(data) || _isStub(data)) {
            data = await postRead(ep).catchError((_) => null);
          }
          if (data != null && !isError(data) && !_isStub(data)) {
            diag[ep] = '✅ رد بنجاح';
            successEps[ep] = '✅ رد بنجاح';
            failedEps.remove(ep);
            final hit = Hit(ep, data);
            hitCache[key] = hit;
            return hit;
          }
          diag[ep] = '❌ رد غير صالح';
        } catch (ex) {
          diag[ep] = '❌ ${shortErr(ex)}';
        }
        failedEps.add(ep);
      }
      if (attempt == 0 && !discoveryDone) {
        await discoverApis();
        continue;
      }
      if (attempt == 1 && sessionPass.isNotEmpty) {
        // Everything failed: the session may have expired. Re-login once
        // and retry the confirmed routes.
        failedEps.removeAll(candidates);
        if (await relogin()) continue;
      }
      break;
    }
    return null;
  }

  /// Some ATP services only answer POST with csrf + empty data (the
  /// Ember views read them that way); GET returns 404 or a stub.
  Future<dynamic> postRead(String ep) async {
    final page = await http('GET', '/', timeoutSec: 5);
    final csrfParam = meta(page, 'csrf_param');
    final csrfToken = meta(page, 'csrf_token');
    final body = <String, dynamic>{'data': <String, dynamic>{}};
    if (csrfParam != null)
      body['csrf'] = {'csrf_param': csrfParam, 'csrf_token': csrfToken};
    final resp = await http('POST', ep,
        body: jsonEncode(body),
        ctype: 'application/json;charset=UTF-8;enp',
        timeoutSec: 5);
    final data = parseAny(resp);
    return (data != null && !isError(data)) ? data : null;
  }

  Future<String> writeTo(String ep, Map<String, dynamic> dataObj) async {
    final page = await http('GET', '/');
    final csrfParam = meta(page, 'csrf_param');
    final csrfToken = meta(page, 'csrf_token');
    final body = <String, dynamic>{'data': dataObj};
    if (csrfParam != null)
      body['csrf'] = {'csrf_param': csrfParam, 'csrf_token': csrfToken};
    final resp = await http('POST', ep,
        body: jsonEncode(body), ctype: 'application/json;charset=UTF-8;enp');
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
      if (k.toLowerCase().contains(needle) && o[k] is! Map && o[k] is! List)
        return k;
    }
  }
  return null;
}

String pick(Map<String, dynamic> o, List<String> names) {
  for (final n in names) {
    for (final k in o.keys) {
      if (k.toLowerCase().contains(n) &&
          o[k] != null &&
          o[k] is! Map &&
          o[k] is! List) {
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
        if (k.toLowerCase().contains(w) &&
            v != null &&
            v is! Map &&
            v is! List) {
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
  if (lk.contains('password') ||
      lk.contains('psk') ||
      lk.contains('passphrase')) return 'كلمة السر';
  if (lk.contains('txpower') ||
      lk.contains('signal') ||
      lk.contains('strength')) return 'قوة الإشارة';
  if (lk.contains('maxstation') ||
      lk.contains('maxsta') ||
      lk.contains('maxclient')) return 'أقصى عدد أجهزة';
  if (lk.contains('downstream') || lk.contains('download'))
    return 'سرعة التحميل';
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
      final looks = objs.isNotEmpty &&
          objs.first.keys.any((k) {
            final lk = k.toLowerCase();
            return lk.contains('mac') ||
                lk.contains('ip') ||
                lk.contains('host') ||
                lk.contains('name');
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
  String addr = routerAddr;
  final nameC = TextEditingController(text: 'البيت');
  final addrC = TextEditingController(text: routerAddr);
  List<Map<String, String>> savedRouters = [
    {'name': 'البيت', 'addr': routerAddr, 'user': 'admin'}
  ];

  @override
  void initState() {
    super.initState();
    _loadPrefs();
  }

  Future<void> _loadPrefs() async {
    final p = await SharedPreferences.getInstance();
    final raw = p.getString('saved_routers');
    if (raw != null) {
      try {
        savedRouters = (jsonDecode(raw) as List)
            .map((e) => Map<String, String>.from(e as Map))
            .toList();
      } catch (_) {}
    }
    setState(() {
      userC.text = p.getString('user') ?? 'admin';
      addr = p.getString('router_addr') ?? routerAddr;
      addrC.text = addr;
      remember = p.getBool('remember') ?? false;
      if (remember) passC.text = p.getString('pass') ?? '';
    });
  }

  Future<void> _login() async {
    addr = addrC.text.trim().isEmpty ? routerAddr : addrC.text.trim();
    final user = userC.text.trim(), pass = passC.text;
    if (user.isEmpty || pass.isEmpty) {
      setState(() => status = 'اكتب اسم المستخدم وكلمة السر الأول');
      return;
    }
    final p = await SharedPreferences.getInstance();
    await p.setString('user', user);
    await p.setString('router_addr', addr);
    savedRouters.removeWhere((r) => r['addr'] == addr);
    savedRouters.insert(0, {
      'name': nameC.text.trim().isEmpty ? 'راوتر' : nameC.text.trim(),
      'addr': addr,
      'user': user
    });
    await p.setString('saved_routers', jsonEncode(savedRouters));
    await p.setBool('remember', remember);
    if (remember) {
      await p.setString('pass', pass);
    } else {
      await p.remove('pass');
    }
    setState(() {
      busy = true;
      status = 'جاري الاتصال بالراوتر...';
    });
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
        builder: (_) =>
            Directionality(textDirection: TextDirection.rtl, child: page)));
  }

  @override
  Widget build(BuildContext context) {
    // Grouped by what Saad reaches for most: network first, then usage,
    // then protection/control, then info.
    final groups = <(String, List<(IconData, String, String, Widget)>)>[
      (
        'الشبكة',
        [
          (
            Icons.wifi_outlined,
            'إعدادات الواي فاي',
            'القناة واسم الشبكة وQR',
            WifiPage(client: client)
          ),
          (
            Icons.people_alt_outlined,
            'الأجهزة المتصلة',
            'شوف وسمّي واحظر',
            DevicesPage(client: client)
          ),
          (
            Icons.cable_outlined,
            'معلومات الخط',
            'جودة وسرعة DSL',
            DslPage(client: client)
          ),
          (
            Icons.data_usage_outlined,
            'استهلاك البيانات',
            'اليوم والشهر والباقة',
            UsagePage(client: client)
          ),
        ]
      ),
      (
        'أدوات',
        [
          (
            Icons.speed,
            'اختبار السرعة',
            'تنزيل ورفع وبينج',
            SpeedPage(client: client)
          ),
          (
            Icons.network_ping_outlined,
            'اختبار Ping',
            'زمن الاستجابة',
            PingPage(client: client)
          ),
          (
            Icons.wifi_find_outlined,
            'إشارة الواي فاي',
            'قوة إشارة الأجهزة',
            SignalPage(client: client)
          ),
          (
            Icons.dns_outlined,
            'اختبار DNS',
            'أسرع سيرفر ليك',
            DnsPage(client: client)
          ),
          (
            Icons.open_in_browser,
            'صفحة الراوتر',
            'واجهة الراوتر الأصلية',
            RouterPage(addr: addr)
          ),
        ]
      ),
      (
        'الاستهلاك والباقة',
        [
          (
            Icons.apartment_outlined,
            'باقة WE الرسمية',
            'المتبقي والتجديد',
            WePage(client: client)
          ),
        ]
      ),
      (
        'الحماية والأمان',
        [
          (
            Icons.block_outlined,
            'التحكم في الوصول',
            'قائمة المحظورين',
            AccessPage(client: client)
          ),
          (
            Icons.shield_outlined,
            'إعدادات DNS',
            'حظر وسرعة وألعاب وحماية',
            DnsPage(client: client)
          ),
          (
            Icons.vpn_key_outlined,
            'إعدادات PPPoE',
            'اسم مستخدم الإنترنت',
            PppoePage(client: client)
          ),
        ]
      ),
      (
        'متقدم وعام',
        [
          (
            Icons.tune_outlined,
            'إعدادات متقدمة',
            'ريستارت وضبط مصنع واختبارات',
            AdvancedPage(client: client)
          ),
          (
            Icons.speed_outlined,
            'تحديد السرعة',
            'المعيار وقوة الإرسال',
            SpeedLimitPage(client: client)
          ),
          (
            Icons.monitor_heart_outlined,
            'التشخيص',
            'حالة الخدمات والمسارات',
            DiagPage(client: client)
          ),
        ]
      ),
    ];
    return Scaffold(
      appBar: AppBar(
        toolbarHeight: 104,
        flexibleSpace: Container(
          decoration: const BoxDecoration(
            gradient: LinearGradient(
                colors: [brownDark, brown, gold],
                begin: Alignment.topRight,
                end: Alignment.bottomLeft),
            borderRadius: BorderRadius.vertical(bottom: Radius.circular(28)),
          ),
        ),
        shape: const RoundedRectangleBorder(
            borderRadius: BorderRadius.vertical(bottom: Radius.circular(28))),
        title:
            const Row(mainAxisAlignment: MainAxisAlignment.center, children: [
          Icon(Icons.wifi, size: 34, color: goldSoft),
          SizedBox(width: 12),
          Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
            Text('شبكتي',
                style: TextStyle(
                    fontSize: 30,
                    fontWeight: FontWeight.bold,
                    color: Colors.white)),
            Text('اتحكم في راوترك بنفسك',
                style: TextStyle(fontSize: 14, color: goldSoft)),
          ]),
        ]),
      ),
      body: ListView(
        padding: const EdgeInsets.all(16),
        children: [
          if (!client.loggedIn) ...[
            const SizedBox(height: 8),
            Card(
                child: Padding(
              padding: const EdgeInsets.fromLTRB(22, 26, 22, 22),
              child: Column(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    Row(children: [
                      Container(
                          width: 56,
                          height: 56,
                          decoration: BoxDecoration(
                              color: goldSoft,
                              shape: BoxShape.circle,
                              border: Border.all(color: gold, width: 1.5)),
                          child: const Icon(Icons.router,
                              color: brownDark, size: 30)),
                      const SizedBox(width: 14),
                      Expanded(
                          child: Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                            Text('تسجيل الدخول على الراوتر',
                                style: TextStyle(
                                    fontSize: 22,
                                    fontWeight: FontWeight.bold,
                                    color: Theme.of(context)
                                        .colorScheme
                                        .onSurface)),
                            const SizedBox(height: 3),
                            Text('بيانات دخول الراوتر نفسه، مرة واحدة',
                                style: TextStyle(
                                    fontSize: 14,
                                    height: 1.4,
                                    color: Theme.of(context)
                                        .colorScheme
                                        .onSurfaceVariant)),
                          ])),
                    ]),
                    const SizedBox(height: 20),
                    const Align(
                        alignment: Alignment.centerRight,
                        child: Text('الشبكات المحفوظة',
                            style: TextStyle(
                                fontSize: 17, fontWeight: FontWeight.bold))),
                    const SizedBox(height: 8),
                    for (final r in savedRouters)
                      Card(
                          color: goldSoft.withValues(alpha: .45),
                          child: ListTile(
                            leading: const Icon(Icons.router, color: brownDark),
                            title: Text(r['name'] ?? 'راوتر',
                                style: const TextStyle(
                                    fontWeight: FontWeight.bold)),
                            subtitle: Text(r['addr'] ?? ''),
                            trailing: IconButton(
                                icon: const Icon(Icons.delete_outline),
                                onPressed: () async {
                                  setState(() => savedRouters.remove(r));
                                  final p =
                                      await SharedPreferences.getInstance();
                                  await p.setString('saved_routers',
                                      jsonEncode(savedRouters));
                                }),
                            onTap: () => setState(() {
                              nameC.text = r['name'] ?? '';
                              addrC.text = r['addr'] ?? routerAddr;
                              addr = addrC.text;
                              userC.text = r['user'] ?? 'admin';
                            }),
                          )),
                    const SizedBox(height: 12),
                    TextField(
                        controller: nameC,
                        decoration: const InputDecoration(
                            labelText: 'اسم الراوتر',
                            prefixIcon:
                                Icon(Icons.home_outlined, color: brown))),
                    const SizedBox(height: 12),
                    TextField(
                        controller: addrC,
                        decoration: const InputDecoration(
                            labelText: 'عنوان الراوتر',
                            prefixIcon:
                                Icon(Icons.lan_outlined, color: brown))),
                    const SizedBox(height: 12),
                    TextField(
                        controller: userC,
                        style: const TextStyle(fontSize: 17),
                        decoration: const InputDecoration(
                            labelText: 'اسم المستخدم',
                            prefixIcon:
                                Icon(Icons.person_outline, color: brown),
                            contentPadding: EdgeInsets.symmetric(
                                horizontal: 16, vertical: 18))),
                    const SizedBox(height: 16),
                    TextField(
                        controller: passC,
                        obscureText: true,
                        style: const TextStyle(fontSize: 17),
                        decoration: const InputDecoration(
                            labelText: 'كلمة السر',
                            prefixIcon: Icon(Icons.lock_outline, color: brown),
                            contentPadding: EdgeInsets.symmetric(
                                horizontal: 16, vertical: 18))),
                    const SizedBox(height: 6),
                    CheckboxListTile(
                        value: remember,
                        onChanged: (v) => setState(() => remember = v ?? false),
                        title: Text('احفظ كلمة السر على الموبايل',
                            style: TextStyle(
                                fontSize: 15,
                                color:
                                    Theme.of(context).colorScheme.onSurface)),
                        controlAffinity: ListTileControlAffinity.leading,
                        contentPadding: EdgeInsets.zero,
                        activeColor: brown),
                    const SizedBox(height: 10),
                    FilledButton.icon(
                        onPressed: busy ? null : _login,
                        icon: busy
                            ? const SizedBox(
                                width: 20,
                                height: 20,
                                child: CircularProgressIndicator(
                                    strokeWidth: 2.5, color: Colors.white))
                            : const Icon(Icons.login),
                        label: Text(busy ? 'جاري الاتصال...' : 'اتصال سريع')),
                    const SizedBox(height: 12),
                    OutlinedButton.icon(
                        onPressed: () =>
                            _open(RouterPage(addr: addrC.text.trim())),
                        icon: const Icon(Icons.open_in_browser),
                        label: const Text('صفحة الراوتر')),
                  ]),
            )),
            const SizedBox(height: 18),
            Row(mainAxisAlignment: MainAxisAlignment.center, children: [
              Icon(Icons.wifi_outlined,
                  size: 18,
                  color: Theme.of(context).colorScheme.onSurfaceVariant),
              const SizedBox(width: 8),
              Flexible(
                  child: Text(
                      'لازم موبايلك يكون متصل بواي فاي البيت عشان التطبيق يوصل للراوتر.',
                      textAlign: TextAlign.center,
                      style: TextStyle(
                          fontSize: 14,
                          height: 1.5,
                          color:
                              Theme.of(context).colorScheme.onSurfaceVariant))),
            ]),
          ] else ...[
            // Clear status card: connected state at a glance.
            Container(
              padding: const EdgeInsets.all(20),
              decoration: BoxDecoration(
                gradient: const LinearGradient(
                    colors: [brownDark, brown],
                    begin: Alignment.topRight,
                    end: Alignment.bottomLeft),
                borderRadius: BorderRadius.circular(24),
                boxShadow: [
                  BoxShadow(
                      color: brown.withValues(alpha: 0.35),
                      blurRadius: 14,
                      offset: const Offset(0, 6))
                ],
              ),
              child: Row(children: [
                Container(
                    width: 62,
                    height: 62,
                    decoration: BoxDecoration(
                        color: goldSoft,
                        shape: BoxShape.circle,
                        border: Border.all(color: gold, width: 2)),
                    child:
                        const Icon(Icons.router, size: 34, color: brownDark)),
                const SizedBox(width: 16),
                Expanded(
                    child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                      const Text('حالة الشبكة',
                          style: TextStyle(fontSize: 15, color: goldSoft)),
                      const SizedBox(height: 2),
                      const Text('متصل بالراوتر',
                          style: TextStyle(
                              fontSize: 23,
                              fontWeight: FontWeight.bold,
                              color: Colors.white)),
                      const SizedBox(height: 2),
                      Text(
                          client.cachedDev?['DeviceName'] != null
                              ? '${client.cachedDev!['DeviceName']}'
                              : 'كل الأقسام جاهزة تحت',
                          style:
                              const TextStyle(fontSize: 14, color: goldSoft)),
                    ])),
                Container(
                    width: 14,
                    height: 14,
                    decoration: const BoxDecoration(
                        color: Color(0xFF4CAF50), shape: BoxShape.circle)),
              ]),
            ),
            for (final group in groups) ...[
              const SizedBox(height: 22),
              Row(children: [
                Container(
                    width: 4,
                    height: 20,
                    decoration: BoxDecoration(
                        color: gold, borderRadius: BorderRadius.circular(2))),
                const SizedBox(width: 8),
                Text(group.$1,
                    style: const TextStyle(
                        fontSize: 18,
                        fontWeight: FontWeight.bold,
                        color: brownDark)),
              ]),
              const SizedBox(height: 12),
              GridView.builder(
                shrinkWrap: true,
                physics: const NeverScrollableScrollPhysics(),
                gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
                    crossAxisCount: 2,
                    crossAxisSpacing: 12,
                    mainAxisSpacing: 12,
                    childAspectRatio: 1.05),
                itemCount: group.$2.length,
                itemBuilder: (_, i) {
                  final sec = group.$2[i];
                  return Card(
                      child: InkWell(
                          borderRadius: BorderRadius.circular(20),
                          onTap: () => _open(sec.$4),
                          child: Padding(
                              padding: const EdgeInsets.all(16),
                              child: Column(
                                  crossAxisAlignment: CrossAxisAlignment.start,
                                  children: [
                                    Container(
                                        width: 52,
                                        height: 52,
                                        decoration: BoxDecoration(
                                            color: goldSoft,
                                            shape: BoxShape.circle,
                                            border: Border.all(
                                                color: gold, width: 1.5)),
                                        child: Icon(sec.$1,
                                            size: 28, color: brownDark)),
                                    const Spacer(),
                                    Text(sec.$2,
                                        style: const TextStyle(
                                            fontSize: 17,
                                            fontWeight: FontWeight.bold)),
                                    const SizedBox(height: 3),
                                    Text(sec.$3,
                                        style: const TextStyle(
                                            fontSize: 13, color: brown)),
                                  ]))));
                },
              ),
            ],
          ],
          if (status.isNotEmpty) ...[
            const SizedBox(height: 16),
            Text(status,
                textAlign: TextAlign.center,
                style: const TextStyle(fontSize: 16)),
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
                NavigationDestination(
                    icon: Icon(Icons.home_outlined, color: brownDark),
                    label: 'الرئيسية'),
                NavigationDestination(
                    icon: Icon(Icons.monitor_heart_outlined, color: brownDark),
                    label: 'النشاط'),
                NavigationDestination(
                    icon: Icon(Icons.settings_outlined, color: brownDark),
                    label: 'الإعدادات'),
              ],
            )
          : null,
    );
  }
}

// ---- Router web page ----
// The in-app Custom Tab showed a black screen on the DG8045 because its
// certificate is self-signed and the tab cannot proceed past the warning.
// Opening the router page in the external browser fixes that: Chrome shows
// the warning with "Advanced > Proceed" for the router's own page.
class RouterPage extends StatefulWidget {
  final String addr;
  const RouterPage({super.key, this.addr = '192.168.1.1'});
  @override
  State<RouterPage> createState() => _RouterPageState();
}

class _RouterPageState extends State<RouterPage> {
  String _msg = 'جاري فتح صفحة الراوتر في المتصفح...';
  @override
  void initState() {
    super.initState();
    _open();
  }

  Future<void> _open() async {
    final uri = Uri.parse(
        'https://${widget.addr.isEmpty ? '192.168.1.1' : widget.addr}/');
    try {
      final ok = await launchUrl(uri, mode: LaunchMode.externalApplication);
      if (mounted) {
        setState(() => _msg = ok
            ? 'صفحة الراوتر اتفتحت في المتصفح. لو ظهر تحذير أمان، دوس «متقدم» وبعدين «متابعة» — دي صفحة راوترك نفسه.'
            : 'ما عرفناش نفتح صفحة الراوتر. اتأكد إنك على واي فاي البيت وجرّب تاني.');
      }
    } catch (_) {
      if (mounted) {
        setState(() => _msg =
            'ما عرفناش نفتح صفحة الراوتر. اتأكد إنك على واي فاي البيت وجرّب تاني.');
      }
    }
  }

  @override
  Widget build(BuildContext context) => Scaffold(
        appBar: AppBar(title: const Text('🌐 صفحة الراوتر')),
        body: Center(
            child: Padding(
          padding: const EdgeInsets.all(24),
          child: Column(mainAxisSize: MainAxisSize.min, children: [
            const Icon(Icons.router, size: 64, color: brown),
            const SizedBox(height: 16),
            Text(_msg,
                textAlign: TextAlign.center,
                style: const TextStyle(fontSize: 17, height: 1.5)),
            const SizedBox(height: 20),
            FilledButton.icon(
                onPressed: _open,
                icon: const Icon(Icons.open_in_browser),
                label: const Text('افتح صفحة الراوتر')),
          ]),
        )),
      );
}

Future<bool> confirmDialog(
    BuildContext context, String title, String msg) async {
  final r = await showDialog<bool>(
      context: context,
      builder: (_) => Directionality(
          textDirection: TextDirection.rtl,
          child: AlertDialog(
            title: Text(title),
            content: Text(msg),
            actions: [
              TextButton(
                  onPressed: () => Navigator.pop(context, false),
                  child: const Text('إلغاء')),
              FilledButton(
                  onPressed: () => Navigator.pop(context, true),
                  child: const Text('أيوه، نفّذ')),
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

  void setInfo(String s) {
    if (mounted)
      setState(() {
        info = s;
        loading = false;
      });
  }

  void sectionError(String title) => setInfo(
      '$title\n\n⚠️ لسه مش قادرين نوصل لخدمة القسم ده في راوترك.\n'
      'افتح قسم «التشخيص» ودوس «فحص عميق» عشان نستخرج خدمة القسم من ملفات الراوتر، وبعدين جرّب تاني.');

  Widget body(String title, List<Widget> children) {
    return Scaffold(
      appBar: AppBar(title: Text(title)),
      body: loading
          ? const Center(
              child: Column(mainAxisSize: MainAxisSize.min, children: [
              CircularProgressIndicator(),
              SizedBox(height: 16),
              Text('جاري التحميل من الراوتر...', style: TextStyle(fontSize: 16))
            ]))
          : ListView(padding: const EdgeInsets.all(16), children: [
              if (info.isNotEmpty)
                Card(
                    child: Padding(
                        padding: const EdgeInsets.all(16),
                        child: SelectableText(info,
                            style:
                                const TextStyle(fontSize: 16, height: 1.5)))),
              const SizedBox(height: 12),
              ...children,
            ]),
    );
  }
}

// ---- Wi-Fi ----
class WifiPage extends SectionPage {
  const WifiPage({super.key, required super.client});
  @override
  State<WifiPage> createState() => _WifiState();
}

class _WifiState extends State<WifiPage> with SectionState {
  final Map<String, TextEditingController> fields = {};
  final Map<String, String> keys = {}; // field id -> router key name
  final Map<String, String> fieldEp = {}; // field id -> route it came from
  final Map<String, Map<String, dynamic>> fieldObj = {}; // id -> source object
  final Map<String, String> labels = {}; // field id -> Arabic label
  bool _refreshing = false;
  @override
  void initState() {
    super.initState();
    loading = false; // fields render immediately; data fills in behind
    _load();
  }

  bool _has(String id) => keys.containsKey(id);
  bool get _coreComplete =>
      _has('ssid') &&
      _has('pass') &&
      _has('channel') &&
      _has('maxsta') &&
      _has('visibility') &&
      _has('security');

  // Field specs: id, label, key needles (best first), excluded substrings.
  // Exclusions stop look-alikes winning, e.g. AutoChannelEnable or
  // ChannelWidth for the channel, SSIDAdvertisementEnabled for the SSID.
  static const _specs = <(String, String, List<String>, List<String>)>[
    (
      'ssid',
      'اسم الشبكة (SSID)',
      [
        'ssidname',
        'wifiname',
        'networkssid',
        'ssid',
        'networkname',
        'wlanname'
      ],
      [
        'broadcast',
        'hide',
        'hidden',
        'advertisement',
        'enable',
        'index',
        'type'
      ]
    ),
    (
      'visibility',
      'حالة الشبكة (ظاهرة/مخفية)',
      [
        'ssidbroadcastenable',
        'ssidbroadcast',
        'broadcastssid',
        'broadcastenable',
        'ssidhide',
        'hidessid',
        'ssidhidden',
        'visibility',
        'broadcast',
        'hidden',
        'advertise'
      ],
      []
    ),
    (
      'security',
      'الأمان (محمي/مفتوح)',
      [
        'securitytype',
        'authtype',
        'authmode',
        'securitymode',
        'encryptionmode',
        'encrypttype',
        'wpamode',
        'wpatype',
        'security',
        'encryption',
        'auth',
        'cipher'
      ],
      ['key', 'password', 'enable']
    ),
    (
      'pass',
      'كلمة سر الواي فاي',
      [
        'wpapsk',
        'ssidpassword',
        'wlanpassword',
        'password',
        'psk',
        'passphrase',
        'presharedkey',
        'preshared',
        'passkey',
        'wifikey',
        'wpakey',
        'key'
      ],
      ['index', 'length', 'type', 'admin', 'login', 'user']
    ),
    (
      'channel',
      'القناة (0 أو auto = تلقائي)',
      [
        'currentchannel',
        'channelinuse',
        'operatingchannel',
        'radiochannel',
        'workchannel',
        'wlanchannel',
        'wifichannel',
        'channelnumber',
        'channelnum',
        'currentchan',
        'operatingchan',
        'channum',
        'channel',
        'chan'
      ],
      ['width', 'enable', 'list', 'available', 'band', 'autochannel']
    ),
    (
      'power',
      'قوة الإشارة',
      ['txpower', 'power', 'signal', 'strength'],
      ['enable']
    ),
    (
      'maxsta',
      'حد الأجهزة المتصلة',
      [
        'maxstationnum',
        'maxstations',
        'maxstation',
        'maxsta',
        'maxclientnum',
        'maxclient',
        'maxuser',
        'maxassoc',
        'maxassociations',
        'stationlimit',
        'userlimit',
        'maxconnect',
        'accesslimit',
        'stationnum',
        'accessnumber',
        'maxnumber',
        'limitnumber'
      ],
      []
    ),
    (
      'rate',
      'حد سرعة الواي فاي (ميجابت/ثانية)',
      [
        'ratelimitmbps',
        'speedlimitmbps',
        'ratelimit',
        'speedlimit',
        'bandwidthlimit',
        'limitbandwidth',
        'maxspeed',
        'maxrate',
        'limitrate',
        'wlanrate',
        'userrate',
        'downratelimit',
        'bandwidth'
      ],
      ['enable']
    ),
  ];

  /// Search every object in a router reply (fields may be split across
  /// nested objects), exact key match first, then prefix, then contains.
  void _absorb(dynamic data, String ep) {
    final objs = <Map<String, dynamic>>[];
    collectObjects(data, objs);
    for (final (id, label, needles, exclude) in _specs) {
      if (_has(id)) continue;
      String? bestKey;
      Map<String, dynamic>? bestObj;
      var bestScore = -1;
      for (final o in objs) {
        for (final k in o.keys) {
          final v = o[k];
          if (v == null || v is Map || v is List) continue;
          final lk = k.toLowerCase();
          if (exclude.any(lk.contains)) continue;
          if (id == 'channel') {
            final vs = '$v'.trim().toLowerCase();
            final vn = int.tryParse(vs);
            if (!(vs == 'auto' || (vn != null && vn >= 0 && vn <= 13)))
              continue;
          }
          for (var i = 0; i < needles.length; i++) {
            final n = needles[i];
            int? score;
            if (lk == n) {
              score = 100 - i;
            } else if (lk.startsWith(n)) {
              score = 60 - i;
            } else if (lk.contains(n)) {
              score = 30 - i;
            }
            if (score != null && score > bestScore) {
              bestScore = score;
              bestKey = k;
              bestObj = o;
            }
          }
        }
      }
      if (bestKey != null && bestObj != null) {
        keys[id] = bestKey;
        fieldEp[id] = ep;
        fieldObj[id] = bestObj;
        labels[id] = label;
        final existing = fields[label];
        if (existing != null) {
          existing.text = '${bestObj[bestKey] ?? ''}';
        } else {
          fields[label] =
              TextEditingController(text: '${bestObj[bestKey] ?? ''}');
        }
      }
    }
    // Keep a merged view for display; never log values to diagnostics.
    final merged = <String, dynamic>{...?client.wifiObj};
    for (final id in keys.keys) {
      merged[keys[id]!] = fieldObj[id]![keys[id]!];
    }
    if (merged.isNotEmpty) client.wifiObj = merged;
    client.diag['خانات الواي فاي'] =
        'لقينا: ${keys.keys.join('، ')}${_coreComplete ? '' : ' — ناقص: ${[
            'ssid',
            'pass',
            'channel',
            'maxsta',
            'visibility',
            'security',
            'rate'
          ].where((i) => !_has(i)).join('، ')}'}';
  }

  Future<bool> _tryRoute(String ep, {int timeoutSec = 3}) async {
    try {
      final resp = await client.http('GET', ep, timeoutSec: timeoutSec);
      var data = client.parseAny(resp);
      if (data == null || client.isError(data) || client._isStub(data)) {
        // GET gave a stub (wlaneffect: haseffective only) or failed:
        // ATP views often read via POST csrf + empty data.
        data = await client.postRead(ep).catchError((_) => null);
      }
      if (data == null || client.isError(data) || client._isStub(data)) {
        client.diag[ep] = '❌ رد غير صالح/فاضي';
        return false;
      }
      client.successEps[ep] = '✅ رد بنجاح';
      client.diag[ep] = '✅ رد بنجاح';
      client.failedEps.remove(ep);
      client.wifiCache[ep] = data;
      final objs = <Map<String, dynamic>>[];
      collectObjects(data, objs);
      final names = <String>{for (final o in objs) ...o.keys}.toList()..sort();
      client.wifiKeysByRoute[ep] = names;
      _absorb(data, ep);
      if (mounted) setState(() {}); // fields appear as soon as they arrive
      return true;
    } catch (ex) {
      client.diag[ep] = '❌ ${client.shortErr(ex)}';
      return false;
    }
  }

  /// Probe routes in parallel batches with short timeouts, stopping as
  /// soon as the core fields are complete.
  Future<bool> _tryRoutesParallel(List<String> routes) async {
    var anyHit = false;
    // Sequential: parallel probing made this router drop replies.
    for (final ep in routes) {
      if (_coreComplete) break;
      if (await _tryRoute(ep)) anyHit = true;
    }
    return anyHit;
  }

  Future<void> _load({bool deep = false}) async {
    if (_refreshing) return;
    _refreshing = true;
    // Instant render from cache; network refresh happens in background.
    keys.clear();
    fieldEp.clear();
    fieldObj.clear();
    labels.clear();
    for (final e in client.wifiCache.entries) {
      _absorb(e.value, e.key);
    }
    if (mounted) setState(() {});
    var anyHit = client.wifiCache.isNotEmpty;
    try {
      // 1) Known-good route first (single fast request), then the other
      //    confirmed form and previously successful routes in parallel.
      final primary = client.wifiEp ?? RouterClient.wifiEps.first;
      if (await _tryRoute(primary)) {
        anyHit = true;
        client.wifiEp = primary;
      }
      if (!_coreComplete) {
        final rest = <String>{
          ...RouterClient.wifiEps.where((e) => e != primary),
          ...client.successEps.keys.where((e) {
            final l = e.toLowerCase();
            return l.contains('wlan') ||
                l.contains('wifi') ||
                l.contains('ssid') ||
                l.contains('radio');
          }),
        }.toList();
        if (await _tryRoutesParallel(rest)) anyHit = true;
      }
      // 2) Deep discovery only when needed: first time fields are missing,
      //    or when Saad presses the deep-scan button. Never on every open.
      var autoScanned = false;
      if (!_coreComplete && (deep || !client.wifiDeepTried)) {
        autoScanned = true;
        client.wifiDeepTried = true;
        await client.discoverApis(force: deep);
        final all = client.discoveredApis
            .where((e) =>
                !RouterClient.wifiEps.contains(e) &&
                !client.wifiCache.containsKey(e) &&
                !e.contains('logout') &&
                !e.contains('user_login') &&
                !e.contains('usbdevice'))
            .toList()
          ..sort((a, b) {
            int rank(String e) {
              final l = e.toLowerCase();
              return (l.contains('wlan') ||
                      l.contains('wifi') ||
                      l.contains('ssid') ||
                      l.contains('radio'))
                  ? 0
                  : 1;
            }

            return rank(a).compareTo(rank(b));
          });
        if (await _tryRoutesParallel(all.take(18).toList())) anyHit = true;
      }
      // 3) Still nothing at all: session may have expired; re-login once.
      if (!anyHit && client.sessionPass.isNotEmpty && await client.relogin()) {
        if (await _tryRoutesParallel(RouterClient.wifiEps)) anyHit = true;
      }
      if (!anyHit) {
        info =
            '📶 إعدادات الواي فاي\n\n⚠️ لسه مش قادرين نوصل لخدمة الواي فاي في راوترك. '
            'اتأكد إنك على واي فاي البيت ودوس «تحديث»، أو «فحص عميق» تحت.';
        return;
      }
      final missing = <String>[
        if (!_has('ssid')) 'اسم الشبكة',
        if (!_has('pass')) 'كلمة السر',
        if (!_has('visibility')) 'مخفية ولا ظاهرة',
        if (!_has('security')) 'نوع الأمان',
        if (!_has('maxsta')) 'حد الأجهزة',
        if (!_has('channel')) 'القناة الحالية',
        if (!_has('rate')) 'حد السرعة بالميجابت',
      ];
      final sb = StringBuffer('📶 إعدادات الواي فاي\n\n');
      if (_has('channel')) {
        final cur = fields[labels['channel']]?.text.trim() ?? '';
        sb.writeln(
            '📡 القناة الحالية: ${cur == '0' || cur.toLowerCase() == 'auto' ? 'تلقائي' : cur}\n');
      }
      if (client.wifiObj != null) sb.writeln(pretty(client.wifiObj));
      if (missing.isNotEmpty) {
        sb.writeln(
            '\n⚠️ الراوتر ما بعتش: ${missing.join('، ')} في الردود اللي وصلتنا'
            '${autoScanned ? ' حتى بعد الفحص العميق' : ''}. '
            'دوس «فحص عميق» تحت لو عاوز نعيد الاستخراج من ملفات الراوتر، '
            'ولو لسه ناقصة ابعت سكرين شوت من «التشخيص».');
      }
      info = sb.toString();
    } finally {
      _refreshing = false;
      if (mounted)
        setState(() {
          loading = false;
        });
    }
  }

  Future<void> _save() async {
    if (!await confirmDialog(context, 'حفظ إعدادات الواي فاي',
        'هيتطبق التعديل على الراوتر، والأجهزة ممكن تفصل وتتصل تاني. متأكد؟'))
      return;
    setState(() => _refreshing = true);
    try {
      // Write each field back to the route/object it came from.
      final byEp = <String, Map<String, dynamic>>{};
      for (final id in keys.keys) {
        final ep = fieldEp[id]!;
        final data = byEp.putIfAbsent(
            ep, () => Map<String, dynamic>.from(fieldObj[id]!));
        final key = keys[id]!;
        final old = fieldObj[id]![key];
        final v = fields[labels[id]]?.text.trim() ?? '';
        if (old is num) {
          data[key] = int.tryParse(v) ?? v;
        } else if (old is bool) {
          data[key] = v.toLowerCase() == 'true';
        } else {
          data[key] = v;
        }
      }
      var ok = true;
      var lastResp = '';
      for (final e in byEp.entries) {
        lastResp = await client.writeTo(e.key, e.value);
        if (!client.writeOk(lastResp)) ok = false;
      }
      setInfo(ok
          ? '📶 اتحفظت الإعدادات بنجاح ✅\n\nلو غيّرت اسم الشبكة أو كلمة السر، اتصل بالشبكة الجديدة من موبايلك.'
          : '📶 الحفظ ما تمش.\nرد الراوتر:\n$lastResp\n\nافتح «تشخيص» وابعت سكرين شوت.');
    } catch (ex) {
      setInfo('حصلت مشكلة في الحفظ: ${client.shortErr(ex)}');
    } finally {
      _refreshing = false;
      if (mounted)
        setState(() {
          loading = false;
        });
    }
  }

  String get _curChannel {
    final cur = fields['القناة (0 أو auto = تلقائي)']?.text.trim() ?? '';
    if (cur.isEmpty) return 'مش ظاهرة من الراوتر';
    return (cur == '0' || cur.toLowerCase() == 'auto') ? 'تلقائي' : 'قناة $cur';
  }

  @override
  Widget build(BuildContext context) => body('📶 إعدادات الواي فاي', [
        if (_refreshing) ...[
          const LinearProgressIndicator(),
          const SizedBox(height: 8),
          const Text('جاري تحديث البيانات من الراوتر في الخلفية...',
              style: TextStyle(color: brown)),
          const SizedBox(height: 12),
        ],
        Card(
          color: Theme.of(context).colorScheme.primaryContainer,
          child: Padding(
            padding: const EdgeInsets.all(16),
            child: Row(children: [
              const Icon(Icons.router, size: 36),
              const SizedBox(width: 12),
              Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
                const Text('أنت على قناة', style: TextStyle(fontSize: 14)),
                Text(_curChannel,
                    style: const TextStyle(
                        fontSize: 26, fontWeight: FontWeight.bold)),
              ]),
            ]),
          ),
        ),
        const SizedBox(height: 12),
        if (!keys.containsKey('channel')) ...[
          const Text(
              '⚠️ الراوتر ما بعتش القناة الحالية في ردوده لحد دلوقتي. '
              'دوس «فحص عميق» تحت عشان نستخرجها من خدمات الواي فاي الحقيقية في الراوتر.',
              style: TextStyle(color: brown)),
          const SizedBox(height: 12),
        ],
        if (true) ...[
          const Text('📡 تبديل القناة',
              style: TextStyle(fontSize: 17, fontWeight: FontWeight.bold)),
          const SizedBox(height: 8),
          DropdownButtonFormField<String>(
            value: () {
              final cur =
                  fields['القناة (0 أو auto = تلقائي)']?.text.trim() ?? '0';
              final n = int.tryParse(cur);
              return (n != null && n >= 1 && n <= 13) ? '$n' : '0';
            }(),
            decoration: const InputDecoration(labelText: 'القناة'),
            items: [
              const DropdownMenuItem(
                  value: '0', child: Text('تلقائي (الراوتر يختار)')),
              for (var i = 1; i <= 13; i++)
                DropdownMenuItem(value: '$i', child: Text('قناة $i')),
            ],
            onChanged: keys.containsKey('channel')
                ? (v) {
                    if (v != null) {
                      fields['القناة (0 أو auto = تلقائي)']?.text = v;
                      setState(() {});
                    }
                  }
                : null,
          ),
          const SizedBox(height: 12),
          const Text('اختار القناة وبعدين دوس «تطبيق» تحت.',
              style: TextStyle(color: brown)),
          const SizedBox(height: 12),
        ],
        if (true) ...[
          const Text('🚦 حد سرعة الواي فاي (ميجابت/ثانية)',
              style: TextStyle(fontSize: 17, fontWeight: FontWeight.bold)),
          const SizedBox(height: 8),
          DropdownButtonFormField<String>(
            value: () {
              final cur =
                  fields['حد سرعة الواي فاي (ميجابت/ثانية)']?.text.trim() ??
                      '0';
              const opts = ['0', '1', '2', '4', '6', '10', '20', '50'];
              return opts.contains(cur) ? cur : '0';
            }(),
            decoration: const InputDecoration(labelText: 'الحد الأقصى للسرعة'),
            items: const [
              DropdownMenuItem(
                  value: '0', child: Text('من غير حد (السرعة كاملة)')),
              DropdownMenuItem(value: '1', child: Text('1 ميجابت')),
              DropdownMenuItem(value: '2', child: Text('2 ميجابت')),
              DropdownMenuItem(value: '4', child: Text('4 ميجابت')),
              DropdownMenuItem(value: '6', child: Text('6 ميجابت')),
              DropdownMenuItem(value: '10', child: Text('10 ميجابت')),
              DropdownMenuItem(value: '20', child: Text('20 ميجابت')),
              DropdownMenuItem(value: '50', child: Text('50 ميجابت')),
            ],
            onChanged: keys.containsKey('rate')
                ? (v) {
                    if (v != null) {
                      fields['حد سرعة الواي فاي (ميجابت/ثانية)']?.text = v;
                      setState(() {});
                    }
                  }
                : null,
          ),
          const SizedBox(height: 8),
          const Text(
              'اختار الحد وبعدين دوس «تطبيق» تحت. '
              'لو الراوتر بيقيس بوحدة تانية، القيمة هتتطبق زي ما هي في خانته.',
              style: TextStyle(color: brown)),
          const SizedBox(height: 12),
        ],
        if (!keys.containsKey('rate')) ...[
          const Text(
              '🚦 حد سرعة الواي فاي بالميجابت: الراوتر ما بعتش خانة تحديد سرعة '
              'في ردوده، فممكن يكون مش بيدعمها من الخدمات اللي وصلنا لها. '
              'جرّب «فحص عميق» تحت، ولو لسه مش ظاهرة يبقى الراوتر مش بيدعمها هنا.',
              style: TextStyle(color: brown)),
          const SizedBox(height: 12),
        ],
        if (true) ...[
          const Text('👁️ حالة الشبكة',
              style: TextStyle(fontSize: 17, fontWeight: FontWeight.bold)),
          const SizedBox(height: 8),
          DropdownButtonFormField<String>(
            value: () {
              final cur =
                  (fields['حالة الشبكة (ظاهرة/مخفية)']?.text.trim() ?? '')
                      .toLowerCase();
              final hidden = cur.contains('hid') ||
                  cur == '0' ||
                  cur == 'false' ||
                  cur == 'off';
              return hidden ? 'hidden' : 'visible';
            }(),
            decoration: const InputDecoration(labelText: 'الحالة'),
            items: const [
              DropdownMenuItem(value: 'visible', child: Text('ظاهرة')),
              DropdownMenuItem(value: 'hidden', child: Text('مخفية')),
            ],
            onChanged: (v) {
              if (v == null) return;
              final old =
                  fields['حالة الشبكة (ظاهرة/مخفية)']?.text.trim() ?? '';
              final isBool =
                  old.toLowerCase() == 'true' || old.toLowerCase() == 'false';
              final isNum = int.tryParse(old) != null;
              fields['حالة الشبكة (ظاهرة/مخفية)']?.text = isBool
                  ? '${v == 'visible'}'
                  : isNum
                      ? (v == 'visible' ? '1' : '0')
                      : v;
              setState(() {});
            },
          ),
          const SizedBox(height: 12),
        ],
        if (true) ...[
          const Text('🔒 الأمان',
              style: TextStyle(fontSize: 17, fontWeight: FontWeight.bold)),
          const SizedBox(height: 8),
          DropdownButtonFormField<String>(
            value: () {
              final cur = (fields['الأمان (محمي/مفتوح)']?.text.trim() ?? '')
                  .toLowerCase();
              final open =
                  cur.contains('open') || cur.contains('none') || cur == '0';
              return open ? 'open' : 'protected';
            }(),
            decoration: const InputDecoration(labelText: 'نوع الأمان'),
            items: const [
              DropdownMenuItem(
                  value: 'protected', child: Text('محمي بكلمة سر')),
              DropdownMenuItem(
                  value: 'open', child: Text('مفتوح (من غير كلمة سر)')),
            ],
            onChanged: (v) {
              if (v == null) return;
              if (v == 'open') {
                fields['الأمان (محمي/مفتوح)']?.text = 'open';
              }
              setState(() {});
            },
          ),
          const SizedBox(height: 8),
          const Text(
              'لو اخترت «مفتوح» الشبكة هتبقى من غير كلمة سر. '
              'للرجوع لمحمي، اكتب كلمة السر ودوس تطبيق.',
              style: TextStyle(color: brown)),
          const SizedBox(height: 12),
        ],
        for (final (id, label) in const [
          ('ssid', 'اسم الشبكة (SSID)'),
          ('pass', 'كلمة سر الواي فاي'),
          ('maxsta', 'حد الأجهزة المتصلة'),
        ])
          if (!keys.containsKey(id)) ...[
            TextField(
                enabled: false,
                decoration: InputDecoration(
                    labelText: label,
                    hintText: 'مش ظاهرة من الراوتر — دوس «فحص عميق» تحت')),
            const SizedBox(height: 12),
          ],
        for (final e in fields.entries.where((e) =>
            labels.values.contains(e.key) &&
            e.key != 'القناة (0 أو auto = تلقائي)' &&
            e.key != 'حالة الشبكة (ظاهرة/مخفية)' &&
            e.key != 'الأمان (محمي/مفتوح)' &&
            e.key != 'حد سرعة الواي فاي (ميجابت/ثانية)')) ...[
          TextField(
              controller: e.value,
              decoration: InputDecoration(labelText: e.key)),
          const SizedBox(height: 12),
        ],
        Card(
            child: ListTile(
          leading: const Icon(Icons.qr_code_2, size: 36, color: brownDark),
          title: const Text('مشاركة بـ QR',
              style: TextStyle(fontWeight: FontWeight.bold)),
          subtitle: const Text('امسح الكود للاتصال بالشبكة'),
          trailing: const Icon(Icons.arrow_back_ios_new, size: 16),
          onTap: () {
            final ssid = fields['اسم الشبكة (SSID)']?.text ?? '';
            final pass = fields['كلمة سر الواي فاي']?.text ?? '';
            if (ssid.isEmpty) {
              setInfo(
                  'اسم الشبكة لسه مش ظاهر من الراوتر، اعمل فحص عميق الأول.');
              return;
            }
            String esc(String v) => v
                .replaceAll(r'\', r'\\')
                .replaceAll(';', r'\;')
                .replaceAll(',', r'\,')
                .replaceAll(':', r'\:');
            final data =
                'WIFI:T:${pass.isEmpty ? 'nopass' : 'WPA'};S:${esc(ssid)};P:${esc(pass)};;';
            showDialog(
                context: context,
                builder: (_) => Directionality(
                    textDirection: TextDirection.rtl,
                    child: AlertDialog(
                        title: Text(ssid),
                        content: SizedBox(
                            width: 240,
                            height: 240,
                            child: QrImageView(
                                data: data, backgroundColor: Colors.white)),
                        actions: [
                          TextButton(
                              onPressed: () => Navigator.pop(context),
                              child: const Text('تمام'))
                        ])));
          },
        )),
        const SizedBox(height: 12),
        if (keys.isNotEmpty) ...[
          FilledButton(onPressed: _save, child: const Text('✅ تطبيق')),
          const SizedBox(height: 12),
        ],
        OutlinedButton(onPressed: () => _load(), child: const Text('🔄 تحديث')),
        const SizedBox(height: 12),
        FilledButton(
            onPressed: () {
              client.failedEps.removeWhere((e) =>
                  e.toLowerCase().contains('wlan') ||
                  e.toLowerCase().contains('wifi') ||
                  e.toLowerCase().contains('ssid'));
              client.wifiDeepTried = false;
              _load(deep: true);
            },
            child: const Text('🔍 فحص عميق لخدمة الواي فاي')),
      ]);
}

// ---- Devices ----
class DevicesPage extends SectionPage {
  const DevicesPage({super.key, required super.client});
  @override
  State<DevicesPage> createState() => _DevicesState();
}

class _DevicesState extends State<DevicesPage> with SectionState {
  List<Map<String, dynamic>> devices = [];
  final macC = TextEditingController();
  Timer? _timer;
  bool _refreshing = false;
  String _updatedAt = '';
  Map<String, String> customNames = {};

  @override
  void initState() {
    super.initState();
    SharedPreferences.getInstance().then((p) {
      final raw = p.getString('device_names');
      if (raw != null && mounted)
        setState(() =>
            customNames = Map<String, String>.from(jsonDecode(raw) as Map));
    });
    _load(); // automatic on open, straight from the confirmed HostInfo service
    _timer =
        Timer.periodic(const Duration(seconds: 15), (_) => _load(silent: true));
  }

  @override
  void dispose() {
    _timer?.cancel();
    super.dispose();
  }

  bool _isActive(Map<String, dynamic> d) {
    final v = d['Active'] ?? d['active'];
    if (v == null) return true;
    return v == true || v == 1 || '$v' == '1' || '$v'.toLowerCase() == 'true';
  }

  int _rssi(Map<String, dynamic> d) =>
      int.tryParse(pick(d, ['rssi', 'signal'])) ?? -999;

  Future<void> _load({bool silent = false}) async {
    if (_refreshing) return;
    _refreshing = true;
    try {
      dynamic data;
      for (var attempt = 0; attempt < 3; attempt++) {
        try {
          final resp =
              await client.http('GET', '/api/system/HostInfo', timeoutSec: 8);
          data = client.parseAny(resp);
          if (data != null && !client.isError(data)) break;
          data = null;
        } catch (ex) {
          client.diag['/api/system/HostInfo'] = '❌ ${client.shortErr(ex)}';
        }
        // Session may have expired: re-login once, automatically.
        if (attempt == 0 && await client.relogin()) continue;
        break;
      }
      if (!mounted) return;
      if (data == null) {
        if (!silent || devices.isEmpty) {
          sectionError('📱 الأجهزة المتصلة');
        }
        return;
      }
      client.successEps['/api/system/HostInfo'] = '✅ رد بنجاح';
      client.diag['/api/system/HostInfo'] = '✅ رد بنجاح';
      final all = findDeviceList(data);
      final active = all.where(_isActive).toList()
        ..sort((a, b) => _rssi(b).compareTo(_rssi(a)));
      devices = active;
      final now = DateTime.now();
      _updatedAt = '${now.hour.toString().padLeft(2, '0')}:'
          '${now.minute.toString().padLeft(2, '0')}:'
          '${now.second.toString().padLeft(2, '0')}';
      if (devices.isEmpty) {
        setInfo(
            '📱 ما فيش أجهزة متصلة دلوقتي.\nآخر تحديث: $_updatedAt — بيحدّث لوحده كل 15 ثانية.');
      } else {
        setInfo('📱 الأجهزة المتصلة دلوقتي: ${devices.length}\n'
            'آخر تحديث: $_updatedAt — بيحدّث لوحده كل 15 ثانية.');
      }
    } finally {
      _refreshing = false;
    }
  }

  Future<void> _macFilter(String mac, bool block) async {
    setState(() => loading = true);
    final eps = <String>[];
    for (final d in client.successEps.keys) {
      if (d.toLowerCase().contains('macfilter')) eps.add(d);
    }
    for (final d in client.discoveredApis) {
      if (d.toLowerCase().contains('macfilter') && !eps.contains(d)) eps.add(d);
    }
    // Only a macfilter route extracted from the router interface is used;
    // guessed paths only ever returned 404 on this firmware.
    for (final ep in eps) {
      try {
        final resp = await client.writeTo(ep, {
          'MACAddress': mac,
          'MacAddress': mac,
          'Enable': block,
          'MacFilterEnable': block,
          'FilterMode': block ? 'Blacklist' : 'Off',
        });
        if (client.writeOk(resp)) {
          setInfo('${block ? '🚫 اتحظر' : '↩️ اتلغى حظر'} $mac ✅\nعبر $ep');
          return;
        }
      } catch (ex) {
        client.diag['POST $ep'] = '❌ ${client.shortErr(ex)}';
      }
    }
    setInfo(
        '🚫 ما قدرناش ننفذ على الراوتر من هنا.\nافتح «تشخيص» وابعت سكرين شوت من فوق.');
  }

  @override
  Widget build(BuildContext context) => body('📱 الأجهزة المتصلة', [
        FilledButton.icon(
            onPressed: () => _load(),
            icon: const Icon(Icons.refresh),
            label: const Text('تحديث الأجهزة دلوقتي')),
        const SizedBox(height: 12),
        for (final d in devices) ...[
          Card(
              child: ListTile(
            leading: const Icon(Icons.devices, size: 32, color: Colors.teal),
            title: Text(customNames[
                    pick(d, ['macaddress', 'mac', 'physaddress'])] ??
                (pick(d, ['hostname', 'devname', 'devicename', 'name', 'host'])
                        .isEmpty
                    ? 'جهاز بدون اسم'
                    : pick(d, [
                        'hostname',
                        'devname',
                        'devicename',
                        'name',
                        'host'
                      ]))),
            subtitle: Text('متصل ✅'
                '${pick(d, [
                  'rssi',
                  'signal'
                ]).isEmpty ? '' : ' • الإشارة: ${pick(d, [
                        'rssi',
                        'signal'
                      ])} dBm'}'
                '${pick(d, [
                  'ipaddress',
                  'ip',
                  'address'
                ]).isEmpty ? '' : '\nالعنوان: ${pick(d, [
                        'ipaddress',
                        'ip',
                        'address'
                      ])}'}'
                '${pick(d, [
                  'macaddress',
                  'mac',
                  'physaddress'
                ]).isEmpty ? '' : '\nMAC: ${pick(d, [
                        'macaddress',
                        'mac',
                        'physaddress'
                      ])}'}'
                '${pick(d, [
                  'leasetime'
                ]).isEmpty ? '' : '\nمدة الإيجار: ${pick(d, ['leasetime'])}'}'),
          )),
          if (pick(d, ['macaddress', 'mac', 'physaddress']).isNotEmpty)
            Row(children: [
              Expanded(
                  child: FilledButton(
                      style: FilledButton.styleFrom(
                          backgroundColor: Colors.red.shade700),
                      onPressed: () async {
                        final mac =
                            pick(d, ['macaddress', 'mac', 'physaddress']);
                        if (await confirmDialog(context, 'حظر جهاز',
                            'هيتحظر الجهاز $mac من الشبكة. متأكد؟'))
                          _macFilter(mac, true);
                      },
                      child: const Text('🚫 حظر'))),
              const SizedBox(width: 8),
              Expanded(
                  child: OutlinedButton.icon(
                      icon: const Icon(Icons.edit_outlined, size: 18),
                      label: const Text('تسمية'),
                      onPressed: () async {
                        final mac =
                            pick(d, ['macaddress', 'mac', 'physaddress']);
                        final c =
                            TextEditingController(text: customNames[mac] ?? '');
                        final name = await showDialog<String>(
                            context: context,
                            builder: (_) => Directionality(
                                textDirection: TextDirection.rtl,
                                child: AlertDialog(
                                    title: const Text('تسمية الجهاز'),
                                    content: TextField(
                                        controller: c,
                                        decoration: const InputDecoration(
                                            labelText: 'الاسم')),
                                    actions: [
                                      TextButton(
                                          onPressed: () =>
                                              Navigator.pop(context),
                                          child: const Text('إلغاء')),
                                      FilledButton(
                                          onPressed: () => Navigator.pop(
                                              context, c.text.trim()),
                                          child: const Text('حفظ'))
                                    ])));
                        if (name != null) {
                          setState(() => name.isEmpty
                              ? customNames.remove(mac)
                              : customNames[mac] = name);
                          final p = await SharedPreferences.getInstance();
                          await p.setString(
                              'device_names', jsonEncode(customNames));
                        }
                      })),
              const SizedBox(width: 8),
              Expanded(
                  child: FilledButton(
                      style: FilledButton.styleFrom(
                          backgroundColor: Colors.green.shade700),
                      onPressed: () async {
                        final mac =
                            pick(d, ['macaddress', 'mac', 'physaddress']);
                        if (await confirmDialog(context, 'إلغاء حظر جهاز',
                            'هيتلغي حظر الجهاز $mac. متأكد؟'))
                          _macFilter(mac, false);
                      },
                      child: const Text('↩️ إلغاء حظر'))),
            ]),
          const SizedBox(height: 12),
        ],
        const Text('إضافة جهاز بالـ MAC (حظر/سماح يدوي)',
            style: TextStyle(fontSize: 17, fontWeight: FontWeight.bold)),
        const SizedBox(height: 8),
        TextField(
            controller: macC,
            decoration: const InputDecoration(hintText: 'AA:BB:CC:DD:EE:FF')),
        const SizedBox(height: 12),
        FilledButton(
            onPressed: () async {
              final mac = macC.text.trim();
              if (mac.isEmpty) {
                setInfo('اكتب الـ MAC الأول');
                return;
              }
              if (await confirmDialog(
                  context, 'إضافة جهاز', 'هيتضاف ويتحظر $mac. متأكد؟'))
                _macFilter(mac, true);
            },
            child: const Text('➕ إضافة وحظر الـ MAC ده')),
      ]);
}

// ---- DSL ----
class DslPage extends SectionPage {
  const DslPage({super.key, required super.client});
  @override
  State<DslPage> createState() => _DslState();
}

class _DslState extends State<DslPage> with SectionState {
  @override
  void initState() {
    super.initState();
    _load();
  }

  String _rate(String v) {
    final n = double.tryParse(v);
    if (n == null) return v;
    if (n > 100000) return '${(n / 1000000).toStringAsFixed(1)} ميجا';
    if (n > 1000) return '${(n / 1000).toStringAsFixed(1)} ميجا';
    return v;
  }

  Future<void> _load() async {
    final hit =
        await client.tryEndpoints(RouterClient.dslEps, ['dsl', 'wan', 'line']);
    if (hit == null) {
      sectionError('🔌 معلومات خط DSL');
      return;
    }
    final sb = StringBuffer('🔌 معلومات خط DSL\n\n');
    final state = findValue(
        hit.data, ['status', 'state', 'linkstatus', 'connectionstatus']);
    final down =
        findValue(hit.data, ['downstream', 'download', 'downrate', 'rxrate']);
    final up = findValue(hit.data, ['upstream', 'upload', 'uprate', 'txrate']);
    if (state.isNotEmpty) sb.writeln('حالة الخط: $state');
    if (down.isNotEmpty) sb.writeln('سرعة التحميل: ${_rate(down)}');
    if (up.isNotEmpty) sb.writeln('سرعة الرفع: ${_rate(up)}');
    final maxDown =
        findValue(hit.data, ['maxdown', 'attainabledown', 'maxrate']);
    final snr = findValue(hit.data, ['snr', 'noisemargin']);
    final att = findValue(hit.data, ['attenuation', 'lineatt']);
    final inter = findValue(hit.data, ['interleave', 'interleaving']);
    final delay = findValue(hit.data, ['delay']);
    final uptime = findValue(hit.data, ['uptime', 'showtime', 'linktime']);
    if (maxDown.isNotEmpty) sb.writeln('أقصى سرعة ممكنة: ${_rate(maxDown)}');
    if (snr.isNotEmpty) sb.writeln('هامش الضوضاء SNR: $snr');
    if (att.isNotEmpty) sb.writeln('توهين الخط: $att');
    if (inter.isNotEmpty) sb.writeln('عمق التشابك: $inter');
    if (delay.isNotEmpty) sb.writeln('تأخير التشابك: $delay');
    if (uptime.isNotEmpty) sb.writeln('مدة تشغيل الخط: $uptime');
    sb.writeln('\n${pretty(hit.data)}');
    setInfo(sb.toString());
  }

  @override
  Widget build(BuildContext context) => body('🔌 معلومات خط DSL', const []);
}

// ---- Usage ----
class UsagePage extends SectionPage {
  const UsagePage({super.key, required super.client});
  @override
  State<UsagePage> createState() => _UsageState();
}

class _UsageState extends State<UsagePage> with SectionState {
  List<(String, double)> daily = [];
  double? todayGb, monthGb, counterGb;
  final pkgC = TextEditingController();
  final renewC = TextEditingController();
  @override
  void initState() {
    super.initState();
    _load();
  }

  void _collectTotals(dynamic data, List<double> out) {
    if (data is Map<String, dynamic>) {
      data.forEach((k, v) {
        final lk = k.toLowerCase();
        if ((lk.contains('byte') ||
                lk.contains('traffic') ||
                lk.contains('total')) &&
            v is num &&
            v > 0) {
          out.add(v.toDouble());
        } else {
          _collectTotals(v, out);
        }
      });
    } else if (data is List) {
      for (final e in data) _collectTotals(e, out);
    }
  }

  Future<void> _load() async {
    // Automatic only: read the router cumulative counter from real routes
    // (discovery over interface files), save the reading, and compute
    // today / month from saved readings. No manual entry.
    final hit = await client.tryEndpoints(
        RouterClient.trafficEps, ['traffic', 'statistic', 'flow', 'wan']);
    final p = await SharedPreferences.getInstance();
    pkgC.text = p.getString('pkg_gb') ?? '';
    renewC.text = p.getString('pkg_renew') ?? '';
    final readings = <(DateTime, double)>[];
    for (final r in p.getStringList('counter_readings') ?? <String>[]) {
      final parts = r.split('|');
      if (parts.length == 2) {
        final t = DateTime.tryParse(parts[0]);
        final v = double.tryParse(parts[1]);
        if (t != null && v != null) readings.add((t, v));
      }
    }
    readings.sort((a, b) => a.$1.compareTo(b.$1));
    double? counter;
    if (hit != null) {
      final totals = <double>[];
      _collectTotals(hit.data, totals);
      if (totals.isNotEmpty) counter = totals.reduce(max) / 1000000000;
    }
    if (counter != null) {
      counterGb = counter;
      final now = DateTime.now();
      // Router reboot resets the counter: start a fresh baseline then.
      if (readings.isNotEmpty && counter < readings.last.$2) readings.clear();
      readings.add((now, counter));
      final cutoff = now.subtract(const Duration(days: 62));
      readings.removeWhere((r) => r.$1.isBefore(cutoff));
      await p.setStringList('counter_readings',
          readings.map((r) => '${r.$1.toIso8601String()}|${r.$2}').toList());
    }
    double? since(DateTime from) {
      if (readings.length < 2) return null;
      final base = readings.lastWhere((r) => !r.$1.isAfter(from),
          orElse: () => readings.first);
      final v = readings.last.$2 - base.$2;
      return v < 0 ? 0 : v;
    }

    final now = DateTime.now();
    todayGb = since(DateTime(now.year, now.month, now.day));
    monthGb = since(DateTime(now.year, now.month, 1));
    daily = [];
    for (var i = 13; i >= 0; i--) {
      final d = DateTime(now.year, now.month, now.day - i);
      final end = d.add(const Duration(days: 1));
      final inDay = readings
          .where((r) => !r.$1.isBefore(d) && r.$1.isBefore(end))
          .toList();
      var v = 0.0;
      if (inDay.isNotEmpty) {
        final before = readings.lastWhere((r) => r.$1.isBefore(d),
            orElse: () => inDay.first);
        v = max(0.0, inDay.last.$2 - before.$2);
      }
      daily.add(('${d.day}/${d.month}', v));
    }
    if (counter == null && readings.isEmpty) {
      setInfo('📊 استهلاك الجيجات\n\n'
          '⚠️ الراوتر مش بيبعت عداد استهلاك تراكمي من الخدمات اللي وصلنا لها، '
          'فمش قادرين نحسب الاستهلاك أوتوماتيك لحد دلوقتي.\n\n'
          'البديل العملي: دوس «فحص عميق» تحت عشان نستخرج خدمة العداد من ملفات الراوتر، '
          'ولو لسه ما ظهرتش يبقى الاستهلاك الدقيق عند شركة النت في حسابك عندهم.');
    } else {
      setInfo('📊 استهلاك الجيجات (أوتوماتيك من عداد الراوتر)\n\n'
          '${counterGb != null ? 'عداد الراوتر التراكمي: ${counterGb!.toStringAsFixed(2)} جيجا\n' : ''}'
          'النهاردة: ${todayGb == null ? 'لسه بنجمع قراءات' : '${todayGb!.toStringAsFixed(2)} جيجا'}\n'
          'الشهر ده: ${monthGb == null ? 'لسه بنجمع قراءات' : '${monthGb!.toStringAsFixed(2)} جيجا'}\n\n'
          'كل ما تفتح القسم بنسجل قراءة، والحساب بيبقى أدق مع الوقت. '
          'لو الراوتر اترستر العداد بيبدأ من جديد وبنبدأ أساس جديد لوحدنا.');
    }
  }

  @override
  Widget build(BuildContext context) {
    final maxV = daily.fold<double>(0, (m, e) => max(m, e.$2));
    final pkg = double.tryParse(pkgC.text) ?? 0;
    return body('📊 استهلاك الجيجات', [
      if (daily.any((e) => e.$2 > 0)) ...[
        const Text('آخر 14 يوم (جيجا)',
            style: TextStyle(fontSize: 17, fontWeight: FontWeight.bold)),
        const SizedBox(height: 12),
        SizedBox(
          height: 140,
          child: Row(
            crossAxisAlignment: CrossAxisAlignment.end,
            children: [
              for (final e in daily)
                Expanded(
                    child: Column(
                  mainAxisAlignment: MainAxisAlignment.end,
                  children: [
                    Text(e.$2 > 0 ? e.$2.toStringAsFixed(1) : '',
                        style: const TextStyle(fontSize: 10)),
                    const SizedBox(height: 4),
                    Container(
                      height: maxV == 0 ? 2 : 8 + 84 * (e.$2 / maxV),
                      margin: const EdgeInsets.symmetric(horizontal: 2),
                      decoration: BoxDecoration(
                        color: gold,
                        borderRadius: BorderRadius.circular(4),
                      ),
                    ),
                    const SizedBox(height: 4),
                    Text(e.$1, style: const TextStyle(fontSize: 9)),
                  ],
                )),
            ],
          ),
        ),
        const SizedBox(height: 20),
      ],
      if (pkg > 0 && monthGb != null) ...[
        Text(
            'استهلاك الشهر: ${(monthGb! / pkg * 100).clamp(0, 100).toStringAsFixed(0)}% من الباقة',
            style: const TextStyle(fontSize: 17, fontWeight: FontWeight.bold)),
        const SizedBox(height: 8),
        LinearProgressIndicator(
            value: (monthGb! / pkg).clamp(0, 1), minHeight: 12),
        const SizedBox(height: 16),
      ],
      TextField(
          controller: pkgC,
          keyboardType: TextInputType.number,
          decoration: const InputDecoration(labelText: 'حجم الباقة (جيجا)')),
      const SizedBox(height: 12),
      TextField(
          controller: renewC,
          keyboardType: TextInputType.number,
          decoration:
              const InputDecoration(labelText: 'يوم تجديد الباقة (1-31)')),
      const SizedBox(height: 12),
      OutlinedButton(
          onPressed: () async {
            final p = await SharedPreferences.getInstance();
            await p.setString('pkg_gb', pkgC.text);
            await p.setString('pkg_renew', renewC.text);
            setState(() {});
          },
          child: const Text('حفظ حجم ويوم تجديد الباقة')),
      const SizedBox(height: 12),
      FilledButton(
          onPressed: () async {
            setState(() => loading = true);
            await _load();
          },
          child: const Text('🔄 تحديث القراءة')),
      const SizedBox(height: 12),
      OutlinedButton(
          onPressed: () async {
            setState(() => loading = true);
            await client.discoverApis(force: true);
            await _load();
          },
          child: const Text('🔍 فحص عميق لخدمة العداد')),
    ]);
  }
}

// ---- WE official package (my.te.eg) ----
// Login once with landline number + WE account password; credentials stay
// on the phone in
// secure storage, later opens are gated by fingerprint when available.
// WE may ask for a captcha image code; we show it and let Saad type it.
class WePage extends SectionPage {
  const WePage({super.key, required super.client});
  @override
  State<WePage> createState() => _WeState();
}

class _WeState extends State<WePage> with SectionState {
  static const _api =
      'https://api-my.te.eg/echannel/service/besapp/base/rest/busiservice';
  final _storage = const FlutterSecureStorage();
  final lineC = TextEditingController();
  final passC = TextEditingController();
  final codeC = TextEditingController();
  String? _captchaB64, _capToken, _landline;
  bool _needCode = false, _hasSaved = false, _unlocked = false, _busy = false;
  String _status = '';
  final Map<String, String> _cookies = {};

  @override
  void initState() {
    super.initState();
    _init();
  }

  void _say(String s) {
    if (mounted)
      setState(() {
        _status = s;
        loading = false;
      });
  }

  Future<void> _init() async {
    final line = await _storage.read(key: 'we_landline');
    _hasSaved = line != null && line.isNotEmpty;
    if (_hasSaved) lineC.text = line!;
    _say(_hasSaved
        ? '🏢 باقة WE الرسمية\n\nحسابك محفوظ على موبايلك بس. دوس «فتح بالبصمة» عشان تشوف استهلاكك الرسمي والمتبقي وتاريخ التجديد.'
        : '🏢 باقة WE الرسمية\n\nاكتب رقم الأرضي وكلمة مرور حساب WE مرة واحدة، '
            'وهتتحفظ على موبايلك بس بشكل آمن، وبعدها الفتح بالبصمة.');
  }

  Future<Map<String, dynamic>> _post(String url, Map<String, dynamic> payload,
      {bool captcha = false}) async {
    final http = HttpClient()..connectionTimeout = const Duration(seconds: 20);
    try {
      final req = await http.postUrl(Uri.parse(url));
      req.headers.set('User-Agent',
          'Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 Chrome/120 Mobile Safari/537.36');
      req.headers.set('Accept', 'application/json, text/plain, */*');
      req.headers.set('Origin', 'https://my.te.eg');
      req.headers.set('Referer', 'https://my.te.eg/');
      req.headers.contentType = ContentType.json;
      if (!captcha) {
        req.headers.set('channelid', '702');
        req.headers.set('isselfcare', 'true');
        if (_csrf != null) req.headers.set('csrftoken', _csrf!);
      }
      if (_cookies.isNotEmpty) {
        req.headers.set('Cookie',
            _cookies.entries.map((e) => '${e.key}=${e.value}').join('; '));
      }
      req.write(jsonEncode(payload));
      final resp = await req.close().timeout(const Duration(seconds: 25));
      for (final c in resp.cookies) {
        _cookies[c.name] = c.value;
      }
      final text = await resp
          .transform(utf8.decoder)
          .join()
          .timeout(const Duration(seconds: 25));
      final data = jsonDecode(text);
      return data is Map<String, dynamic> ? data : <String, dynamic>{};
    } finally {
      http.close(force: true);
    }
  }

  String? _csrf;
  bool _ok(Map<String, dynamic> v) =>
      '${(v['header'] as Map?)?['retCode'] ?? ''}' == '0';
  String _msg(Map<String, dynamic> v) {
    final h = v['header'] as Map? ?? {};
    return '${h['retMsg'] ?? h['errorMsg'] ?? h['description'] ?? 'رمز الخطأ ${h['retCode'] ?? '?'}'}';
  }

  String _normalize(String raw) {
    var s = raw.replaceAll(RegExp(r'[^0-9]'), '');
    if (!s.startsWith('0')) s = '0$s';
    return s;
  }

  Future<bool> _biometric() async {
    try {
      final auth = LocalAuthentication();
      if (!await auth.isDeviceSupported()) return false;
      return await auth.authenticate(
        localizedReason: 'افتح باقة WE الرسمية بالبصمة',
        options: const AuthenticationOptions(biometricOnly: true),
      );
    } catch (_) {
      return false;
    }
  }

  Future<void> _unlockAndFetch() async {
    if (_busy) return;
    setState(() {
      _busy = true;
      loading = false;
    });
    _say('🏢 جاري الفتح بالبصمة...');
    final okBio = await _biometric();
    if (!okBio && !_unlocked) {
      if (mounted) setState(() => _busy = false);
      _say('🏢 البصمة ما اتعرفتش أو مش متاحة على الموبايل.\n'
          'اكتب كلمة السر تحت ودوس «دخول» عشان تكمل.');
      return;
    }
    _unlocked = true;
    final line = await _storage.read(key: 'we_landline') ?? lineC.text;
    final pass = await _storage.read(key: 'we_password') ?? '';
    await _login(line, pass);
  }

  Future<void> _login(String userRaw, String password,
      {String? imgCode, bool retried = false}) async {
    if (mounted)
      setState(() {
        _busy = true;
        loading = false;
      });
    _say('🏢 جاري الاتصال بـ WE... استنى ثواني.');
    try {
      // Landline number (e.g. 02xxxxxxxx); WE's API wants FBB<digits>.
      final digits = userRaw.replaceAll(RegExp(r'[^0-9]'), '');
      if (digits.length < 9 || digits.length > 11) {
        _say('🏢 رقم الأرضي مش مفهوم. اكتبه كامل بكود المحافظة، '
            'مثال: 02xxxxxxxx');
        return;
      }
      final landline = _normalize(digits);
      _landline = landline;
      if (_capToken == null || imgCode == null) {
        final cap = await _post(
            'https://captcha.te.eg/api/Captcha/GenerateCaptcha',
            {
              'merchantName': 'E-Care',
              'serviceName': 'Login',
              'identifier': landline
            },
            captcha: true);
        _capToken = '${cap['token'] ?? ''}';
        if ('${cap['status']}'.toLowerCase() == 'blocked' ||
            _capToken!.isEmpty) {
          _say(
              '🏢 WE أوقفت محاولات الدخول مؤقتًا بسبب محاولات كثيرة. استنى شوية وحاول تاني.');
          return;
        }
        if (cap['requireInteraction'] == true && imgCode == null) {
          _needCode = true;
          var img = '${cap['captcha'] ?? ''}';
          if (img.contains(',')) img = img.split(',').last;
          _captchaB64 = img;
          _say(
              '🏢 WE طالبة كود تحقق.\nاكتب الرمز اللي في الصورة تحت ودوس «تأكيد الكود والدخول».');
          return;
        }
      }
      final payload = <String, dynamic>{
        'acctId': 'FBB${landline.substring(1)}',
        'password': password,
        'appLocale': 'en-US',
        'isSelfcare': 'Y',
        'isMobile': 'N',
        'imgCacheKey': _capToken,
        if (imgCode != null && imgCode.isNotEmpty) 'imgCode': imgCode.trim(),
      };
      final v = await _post('$_api/v1/auth/userAuthenticate', payload);
      if (!_ok(v)) {
        _capToken = null;
        final m = _msg(v).toLowerCase();
        if (m.contains('captcha') ||
            m.contains('verification') ||
            m.contains('imgcode')) {
          if (!retried) {
            await _login(userRaw, password, retried: true);
            return;
          }
          _say('🏢 WE طالبة كود تحقق ومش راضية تكمل من هنا.\n'
              'البديل: افتح تطبيق WE بالبصمة وشوف الباقة منه، أو جرّب تاني بعد شوية.');
          return;
        }
        _say('🏢 WE رفضت الدخول: ${_msg(v)}\n'
            'تأكد من رقم الأرضي وكلمة سر حساب WE (مش باسورد الواي فاي ولا الإنترنت المنزلي).\n'
            'لو ناسي كلمة السر، اعمل «نسيت كلمة السر» في تطبيق WE، أو افتحه بالبصمة وشوف الباقة منه.');
        return;
      }
      _needCode = false;
      _captchaB64 = null;
      _capToken = null;
      final body = v['body'] as Map<String, dynamic>? ?? {};
      _csrf = '${body['csrfToken'] ?? ''}';
      final subId = '${(body['subscriber'] as Map?)?['subscriberId'] ?? ''}';
      final acctId = '${(body['account'] as Map?)?['acctId'] ?? ''}';
      await _storage.write(key: 'we_landline', value: landline);
      await _storage.delete(key: 'we_username');
      await _storage.write(key: 'we_password', value: password);
      _hasSaved = true;
      _unlocked = true;
      await _fetchQuota(landline, subId, acctId);
    } catch (ex) {
      _say('🏢 تعذر الاتصال بـ WE: ${client.shortErr(ex)}\n'
          'تأكد من الإنترنت وحاول تاني، أو افتح تطبيق WE بالبصمة.');
    } finally {
      if (mounted)
        setState(() {
          _busy = false;
          loading = false;
        });
    }
  }

  double? _f(dynamic v) =>
      v is num ? v.toDouble() : double.tryParse('${v ?? ''}');
  double _toGb(double amount, String unit) {
    final u = unit.toLowerCase();
    if (u.contains('kb')) return amount / 1048576;
    if (u.contains('mb')) return amount / 1024;
    if (u.contains('byte') || u == 'b') return amount / 1073741824;
    return amount;
  }

  String _date(dynamic ms) {
    final v = _f(ms);
    if (v == null || v <= 0) return '';
    final d = DateTime.fromMillisecondsSinceEpoch(v.toInt());
    return '${d.year}-${d.month.toString().padLeft(2, '0')}-${d.day.toString().padLeft(2, '0')}';
  }

  Future<void> _fetchQuota(String landline, String subId, String acctId) async {
    double? balance;
    if (acctId.isNotEmpty) {
      try {
        final bv = await _post('$_api/cbs/ar/queryBalance', {'acctId': acctId});
        if (_ok(bv)) {
          final list = (bv['body'] as Map?)?['balanceInfo'] as List?;
          if (list != null && list.isNotEmpty) {
            final amt = _f((list.first as Map)['totalAmount']);
            if (amt != null) balance = amt / 10000;
          }
        }
      } catch (_) {}
    }
    final offers = await _post('$_api/cz/v1/auth/getSubscribedOfferings', {
      'msisdn': 'FBB${landline.substring(1)}',
      'numberServiceType': 'FBB',
      'groupId': ''
    });
    if (!_ok(offers)) {
      _say(
          '🏢 دخلنا WE بس ما عرفناش نجيب الباقة: ${_msg(offers)}\nجرّب تاني أو افتح تطبيق WE.');
      return;
    }
    final list = (offers['body'] as Map?)?['offeringList'] as List? ?? [];
    Map main = {};
    for (final o in list) {
      if (o is Map &&
          (o['main'] == true || '${o['main']}'.toLowerCase() == 'true')) {
        main = o;
        break;
      }
    }
    if (main.isEmpty && list.isNotEmpty) main = list.first as Map;
    final mainOfferId = '${main['mainOfferingId'] ?? main['offerId'] ?? ''}';
    final offerName =
        '${main['offerArName'] ?? main['offerEnName'] ?? main['offeringName'] ?? 'باقة WE'}';
    final renewMs = main['renewalDate'] ??
        (main['offeringRenewInfo'] as Map?)?['offerRenewDate'];
    final units = await _post('$_api/cz/cbs/bb/queryFreeUnit',
        {'subscriberId': subId, 'mainOfferId': mainOfferId});
    if (!_ok(units)) {
      _say(
          '🏢 دخلنا WE بس ما عرفناش نجيب الاستهلاك: ${_msg(units)}\nجرّب تاني أو افتح تطبيق WE.');
      return;
    }
    var total = 0.0, remain = 0.0;
    final lines = <String>[];
    String expire = '';
    final bodyList = units['body'] as List? ?? [];
    for (final group in bodyList) {
      if (group is! Map) continue;
      final details = group['freeUnitBeanDetailList'] as List?;
      if (details != null) {
        for (final det in details) {
          if (det is! Map) continue;
          final tot = _f(det['initialAmount']);
          final rem = _f(det['currentAmount']);
          if (tot == null || rem == null) continue;
          final unit =
              '${det['measureUnitName'] ?? det['measureUnit'] ?? group['measureUnit'] ?? 'GB'}';
          final totGb = _toGb(tot, unit), remGb = _toGb(rem, unit);
          if (totGb <= 0) continue;
          total += totGb;
          remain += remGb;
          final name =
              '${det['offeringName'] ?? det['freeUnitTypeName'] ?? 'باقة'}';
          lines.add(
              '• $name: متبقي ${remGb.toStringAsFixed(2)} من ${totGb.toStringAsFixed(2)} جيجا');
          final ex = _date(det['expireTime']);
          if (expire.isEmpty && ex.isNotEmpty) expire = ex;
        }
      } else {
        final tot = _f(group['total']), rem = _f(group['remain']);
        if (tot != null && rem != null && tot > 0) {
          total += tot;
          remain += rem;
          lines.add(
              '• ${group['offerName'] ?? group['offeringName'] ?? 'باقة WE'}: '
              'متبقي ${rem.toStringAsFixed(2)} من ${tot.toStringAsFixed(2)} جيجا');
          final ex = _date(group['expireTime']);
          if (expire.isEmpty && ex.isNotEmpty) expire = ex;
        }
      }
    }
    if (expire.isEmpty) expire = _date(renewMs);
    final used = max(0.0, total - remain);
    final pct = total > 0 ? used / total * 100 : 0.0;
    _say('🏢 باقة WE الرسمية\n\n'
        '$offerName\n'
        'المتبقي: ${remain.toStringAsFixed(2)} جيجا\n'
        'المستهلك: ${used.toStringAsFixed(2)} من ${total.toStringAsFixed(2)} جيجا (${pct.toStringAsFixed(1)}%)\n'
        '${expire.isNotEmpty ? 'تاريخ التجديد/الانتهاء: $expire\n' : ''}'
        '${balance != null ? 'الرصيد: ${balance.toStringAsFixed(2)} جنيه\n' : ''}'
        '\n${lines.join('\n')}');
  }

  @override
  Widget build(BuildContext context) => body('🏢 باقة WE الرسمية', [
        if (_status.isNotEmpty) ...[
          Card(
              child: Padding(
                  padding: const EdgeInsets.all(16),
                  child: SelectableText(_status,
                      style: const TextStyle(fontSize: 16, height: 1.5)))),
          const SizedBox(height: 12),
        ],
        if (_busy) ...[
          const Row(children: [
            SizedBox(
                width: 22,
                height: 22,
                child: CircularProgressIndicator(strokeWidth: 3)),
            SizedBox(width: 12),
            Expanded(
                child: Text('جاري الاتصال بـ WE...',
                    style: TextStyle(fontSize: 16)))
          ]),
          const SizedBox(height: 12),
        ],
        if (_needCode && _captchaB64 != null && _captchaB64!.isNotEmpty) ...[
          const Text('كود التحقق من WE',
              style: TextStyle(fontSize: 17, fontWeight: FontWeight.bold)),
          const SizedBox(height: 8),
          Image.memory(base64Decode(_captchaB64!),
              height: 80, fit: BoxFit.contain),
          const SizedBox(height: 8),
          TextField(
              controller: codeC,
              decoration: const InputDecoration(
                  labelText: 'اكتب الرمز اللي في الصورة')),
          const SizedBox(height: 12),
          FilledButton(
              onPressed: _busy
                  ? null
                  : () async {
                      final pass = passC.text.isNotEmpty
                          ? passC.text
                          : await _storage.read(key: 'we_password') ?? '';
                      await _login(_landline ?? lineC.text, pass,
                          imgCode: codeC.text);
                    },
              child: const Text('تأكيد الكود والدخول')),
          const SizedBox(height: 12),
        ],
        if (_hasSaved && !_unlocked) ...[
          FilledButton.icon(
            onPressed: _busy ? null : _unlockAndFetch,
            icon: const Icon(Icons.fingerprint),
            label: const Text('فتح بالبصمة'),
          ),
          const SizedBox(height: 16),
        ],
        TextField(
            controller: lineC,
            keyboardType: TextInputType.phone,
            decoration: const InputDecoration(
                labelText: 'رقم الأرضي', hintText: 'مثال: 02xxxxxxxx')),
        const SizedBox(height: 12),
        TextField(
            controller: passC,
            obscureText: true,
            decoration: const InputDecoration(labelText: 'كلمة مرور حساب WE')),
        const SizedBox(height: 12),
        FilledButton(
            onPressed: _busy
                ? null
                : () async {
                    if (lineC.text.trim().isEmpty || passC.text.isEmpty) {
                      _say('🏢 اكتب رقم الأرضي وكلمة مرور حساب WE الأول.');
                      return;
                    }
                    _capToken = null;
                    await _login(lineC.text, passC.text);
                  },
            child: const Text('دخول وعرض الباقة')),
        const SizedBox(height: 12),
        if (_hasSaved)
          OutlinedButton(
              onPressed: () async {
                await _storage.delete(key: 'we_username');
                await _storage.delete(key: 'we_landline');
                await _storage.delete(key: 'we_password');
                setState(() {
                  _hasSaved = false;
                  _unlocked = false;
                });
                passC.clear();
                _say(
                    '🏢 اتمسح حساب WE من الموبايل. تقدر تدخل من جديد في أي وقت.');
              },
              child: const Text('مسح الحساب المحفوظ')),
        const SizedBox(height: 8),
        const Text(
            'بياناتك بتتحفظ على موبايلك بس بشكل آمن، وبتتبعت لـ WE بس عشان تجيب باقتك.',
            style: TextStyle(color: brown)),
      ]);
}

// ---- DNS ----
class DnsPage extends SectionPage {
  const DnsPage({super.key, required super.client});
  @override
  State<DnsPage> createState() => _DnsState();
}

class _DnsState extends State<DnsPage> with SectionState {
  static const servers = <(String, String, String, String)>[
    (
      'حظر المواقع الإباحية',
      'CleanBrowsing Family',
      '185.228.168.168',
      '185.228.169.168'
    ),
    (
      'حظر المواقع الإباحية',
      'OpenDNS Family Shield',
      '208.67.222.123',
      '208.67.220.123'
    ),
    ('حظر المواقع الإباحية', 'Cloudflare Family', '1.1.1.3', '1.0.0.3'),
    ('حظر المواقع الإباحية', 'AdGuard Family', '94.140.14.15', '94.140.15.16'),
    ('حظر المواقع الإباحية', 'Yandex Family', '77.88.8.7', '77.88.8.3'),
    ('أسرع نت', 'Cloudflare', '1.1.1.1', '1.0.0.1'),
    ('أسرع نت', 'Google', '8.8.8.8', '8.8.4.4'),
    ('أسرع نت', 'NextDNS', '45.90.28.0', '45.90.30.0'),
    ('للألعاب', 'Cloudflare', '1.1.1.1', '1.0.0.1'),
    ('للألعاب', 'Google', '8.8.8.8', '8.8.4.4'),
    ('للألعاب', 'Level3', '4.2.2.1', '4.2.2.2'),
    ('للألعاب', 'OpenDNS', '208.67.222.222', '208.67.220.220'),
    ('حماية وأمان', 'Quad9', '9.9.9.9', '149.112.112.112'),
    ('حماية وأمان', 'AdGuard', '94.140.14.14', '94.140.15.15'),
    ('حماية وأمان', 'Comodo Secure', '8.26.56.26', '8.20.247.20'),
    ('حماية وأمان', 'Norton', '199.85.126.10', '199.85.127.10'),
    ('تلقائي', 'DNS شركة النت (تلقائي)', '', ''),
  ];
  final primaryC = TextEditingController();
  final secondaryC = TextEditingController();
  final Map<String, String> pings = {};
  String selected = '';
  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _ping(String ip) async {
    if (ip.isEmpty) return;
    setState(() => pings[ip] = '...');
    final sw = Stopwatch()..start();
    try {
      final s =
          await Socket.connect(ip, 53, timeout: const Duration(seconds: 3));
      sw.stop();
      s.destroy();
      if (mounted) setState(() => pings[ip] = '${sw.elapsedMilliseconds}ms');
    } catch (_) {
      if (mounted) setState(() => pings[ip] = 'ما ردش');
    }
  }

  Future<void> _load() async {
    final hit = await client.tryEndpoints(RouterClient.dnsEps, ['dns', 'dhcp']);
    if (hit != null && hit.obj != null) {
      client.dnsEp = hit.ep;
      client.dnsObj = hit.obj;
      final all = <Map<String, dynamic>>[];
      collectObjects(hit.data, all);
      for (final o in all) {
        if (findKey(o, ['dns']) != null) {
          client.dnsObj = o;
          break;
        }
      }
      setInfo(
          '🛡️ إعدادات DNS الحالية\n\n${pretty(client.dnsObj)}\nاختار نوع DNS من الأزرار تحت.');
    } else {
      // DNS section always opens with its buttons, even if reading current
      // settings failed; applying will explain if no endpoint is available.
      client.dnsEp = null;
      client.dnsObj = null;
      setInfo(
          '🛡️ DNS وحجب المواقع\n\nما قدرناش نقرأ إعدادات DNS الحالية من الراوتر، '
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
      final pKey = findKey(
          data, ['primarydns', 'dnsprimary', 'dns1', 'dnsserver1', 'dns']);
      final sKey =
          findKey(data, ['secondarydns', 'dnssecondary', 'dns2', 'dnsserver2']);
      if (pKey == null) {
        setInfo('🛡️ الحقول اللي رد بيها الراوتر:\n\n${pretty(client.dnsObj)}');
        return;
      }
      data[pKey] = primary;
      if (sKey != null) data[sKey] = secondary;
      final enKey =
          findKey(data, ['dnsenable', 'usedns', 'dnsmanual', 'manualdns']);
      if (enKey != null && data[enKey] is bool)
        data[enKey] = primary.isNotEmpty;
      final resp = await client.writeTo(client.dnsEp!, data);
      setInfo(client.writeOk(resp)
          ? '🛡️ اتغير DNS بنجاح ✅\nالجديد: ${primary.isEmpty ? 'تلقائي من الشركة' : '$primary / $secondary'}'
          : '🛡️ التغيير ما تمش.\nرد الراوتر:\n$resp\n\nافتح «تشخيص» وابعت سكرين شوت.');
    } catch (ex) {
      setInfo('حصلت مشكلة في تغيير DNS: ${client.shortErr(ex)}');
    }
  }

  @override
  Widget build(BuildContext context) => body('🛡️ DNS وحجب إباحي', [
        const Text('اختار سيرفر DNS، وقيس البنج، وبعدين دوس تطبيق',
            style: TextStyle(fontSize: 16, fontWeight: FontWeight.bold)),
        const SizedBox(height: 8),
        for (final cat in servers.map((e) => e.$1).toSet()) ...[
          Padding(
              padding: const EdgeInsets.only(top: 14, bottom: 8),
              child: Text(cat,
                  style: const TextStyle(
                      fontSize: 18,
                      fontWeight: FontWeight.bold,
                      color: brownDark))),
          for (final s in servers.where((e) => e.$1 == cat))
            Card(
                child: ListTile(
              leading: Radio<String>(
                value: '${s.$1}|${s.$2}',
                groupValue: selected,
                onChanged: (v) => setState(() {
                  selected = v ?? '';
                  primaryC.text = s.$3;
                  secondaryC.text = s.$4;
                }),
              ),
              title: Text(s.$2),
              subtitle:
                  Text(s.$3.isEmpty ? 'تلقائي من الشركة' : '${s.$3} / ${s.$4}'),
              trailing: s.$3.isEmpty
                  ? null
                  : TextButton(
                      onPressed: () => _ping(s.$3),
                      child: Text(pings[s.$3] ?? 'بنج')),
              onTap: () => setState(() {
                selected = '${s.$1}|${s.$2}';
                primaryC.text = s.$3;
                secondaryC.text = s.$4;
              }),
            )),
        ],
        const SizedBox(height: 12),
        TextField(
            controller: primaryC,
            decoration: const InputDecoration(labelText: 'DNS الأساسي')),
        const SizedBox(height: 12),
        TextField(
            controller: secondaryC,
            decoration: const InputDecoration(labelText: 'DNS الثانوي')),
        const SizedBox(height: 12),
        FilledButton(
            onPressed: () async {
              if (await confirmDialog(
                  context,
                  'تغيير DNS',
                  'هيتغير DNS الراوتر إلى: ${primaryC.text.trim().isEmpty ? 'تلقائي من الشركة' : primaryC.text.trim()}\n'
                      'الأجهزة ممكن تحتاج تفصل وتتصل تاني. متأكد؟')) {
                _apply(primaryC.text.trim(), secondaryC.text.trim());
              }
            },
            child: const Text('✅ تطبيق')),
        const SizedBox(height: 12),
        OutlinedButton(
            onPressed: () async {
              setState(() => loading = true);
              await _load();
            },
            child: const Text('🔄 تحديث')),
      ]);
}

// ---- Reboot ----
class RebootPage extends SectionPage {
  const RebootPage({super.key, required super.client});
  @override
  State<RebootPage> createState() => _RebootState();
}

class _RebootState extends State<RebootPage> with SectionState {
  @override
  void initState() {
    super.initState();
    loading = false;
    info = 'إعادة تشغيل الراوتر هتفصل النت دقايق لحد ما يرجع يشتغل.';
  }

  Future<void> _reboot() async {
    if (!await confirmDialog(context, 'إعادة تشغيل الراوتر',
        'النت هيفصل دقايق لحد ما الراوتر يرجع يشتغل. متأكد؟')) return;
    setState(() => loading = true);
    final eps = <String>[
      ...RouterClient.rebootEps
    ]; // working routes, keep as-is
    for (final d in client.discoveredApis) {
      final low = d.toLowerCase();
      if ((low.contains('reboot') || low.contains('restart')) &&
          !eps.contains(d)) eps.add(d);
    }
    for (final ep in eps) {
      try {
        final resp = await client.writeTo(ep, {});
        if (client.writeOk(resp)) {
          client.loggedIn = false;
          setInfo(
              '🔄 الراوتر بيعيد تشغيله دلوقتي.\nاستنى 2-3 دقايق، واتأكد إنك اتصلت بالواي فاي، وبعدين ارجع وادخل تاني.');
          return;
        }
      } catch (ex) {
        client.diag['POST $ep'] = '❌ ${client.shortErr(ex)}';
      }
    }
    setInfo(
        '🔄 إعادة التشغيل ما تمتش من هنا.\nافتح «تشخيص» وابعت سكرين شوت من فوق.');
  }

  @override
  Widget build(BuildContext context) => body('🔄 إعادة تشغيل الراوتر', [
        FilledButton(
            style: FilledButton.styleFrom(backgroundColor: Colors.red.shade700),
            onPressed: _reboot,
            child: const Text('🔄 إعادة تشغيل الراوتر')),
      ]);
}

// ---- Diagnostics: successful endpoints first ----
class DiagPage extends SectionPage {
  const DiagPage({super.key, required super.client});
  @override
  State<DiagPage> createState() => _DiagState();
}

class _DiagState extends State<DiagPage> with SectionState {
  @override
  void initState() {
    super.initState();
    _build();
  }

  void _build() {
    final sb = StringBuffer('🩺 تشخيص الاتصال بالراوتر\n\n');
    sb.writeln('🗺️ خريطة المسارات الحقيقية المؤكدة:');
    RouterClient.confirmedEps.forEach((k, v) => sb.writeln('• $k: $v'));
    sb.writeln('\n✅ المسارات الناجحة (${client.successEps.length}):');
    if (client.successEps.isEmpty) sb.writeln('— لسه ما فيش مسارات ناجحة');
    client.successEps.forEach((k, v) => sb.writeln('• $k\n   $v'));
    sb.writeln('\n📶 خانات الواي فاي في كل مسار رد (أسماء بس، من غير قيم):');
    if (client.wifiKeysByRoute.isEmpty) {
      sb.writeln('— افتح قسم الواي فاي الأول عشان نجمع الخانات');
    }
    client.wifiKeysByRoute
        .forEach((k, v) => sb.writeln('• $k\n   ${v.join('، ')}'));
    sb.writeln('\n📋 ملاحظات الأقسام:');
    client.diag.forEach((k, v) {
      if (!v.startsWith('❌')) sb.writeln('• $k: $v');
    });
    sb.writeln('\nعنوان الراوتر: ${client.base}');
    sb.writeln('حالة الدخول: ${client.loggedIn ? 'داخل ✅' : 'مش داخل'}');
    sb.writeln(
        'الكوكي: ${client.cookie.isEmpty ? 'مش موجود ❌' : 'موجود ✅ طوله ${client.cookie.length}، أسماؤه: ${client.cookieJar.keys.toList()}'}');
    sb.writeln('deviceinfo: ${client.knownDev}');
    sb.writeln('lan_host: ${client.knownLan}');
    final failures =
        client.diag.entries.where((e) => e.value.startsWith('❌')).length;
    sb.writeln('\nمحاولات فاشلة: $failures (مش معروضة عشان التشخيص يفضل نضيف)');
    sb.writeln('\nobjNames المستخرجة (${client.objNames.length}):');
    for (final o in client.objNames) sb.writeln('• $o');
    sb.writeln('\nالملفات اللي اتجابت (${client.fetchedFiles.length}):');
    for (final f in client.fetchedFiles) sb.writeln('• $f');
    sb.writeln(
        '\nمسارات مستخرجة من ملفات واجهة الراوتر (${client.discoveredApis.length}):');
    if (client.discoveredApis.isEmpty) {
      sb.writeln('— لسه ما عملناش فحص عميق، دوس الزرار تحت');
    }
    for (final a in client.discoveredApis) {
      final src = client.discoveredSource[a];
      sb.writeln('• $a${src == null ? '' : '  (من $src)'}');
    }
    sb.writeln('\nلو قسم مش شغال، اعمل فحص عميق وابعت سكرين شوت من الصفحة دي.');
    info = sb.toString();
    loading = false;
  }

  @override
  Widget build(BuildContext context) => body('🩺 تشخيص', [
        FilledButton(
            onPressed: () async {
              setState(() => loading = true);
              await client.discoverApis(force: true);
              if (mounted) setState(_build);
            },
            child: const Text('🔍 فحص عميق: استخراج الخدمات من ملفات الراوتر')),
        const SizedBox(height: 12),
        FilledButton(
            onPressed: () => setState(_build),
            child: const Text('تحديث التشخيص')),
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
        builder: (_, mode, __) =>
            ListView(padding: const EdgeInsets.all(16), children: [
          const Text('شكل التطبيق',
              style: TextStyle(fontSize: 22, fontWeight: FontWeight.bold)),
          const SizedBox(height: 6),
          const Text('اختار الثيم اللي يريح عينك، وهنفتكره المرة الجاية.',
              style: TextStyle(color: brown)),
          const SizedBox(height: 16),
          for (final (m, icon, title, sub)
              in <(ThemeMode, IconData, String, String)>[
            (
              ThemeMode.light,
              Icons.light_mode_outlined,
              'فاتح',
              'كريمي وبني وذهبي'
            ),
            (
              ThemeMode.dark,
              Icons.dark_mode_outlined,
              'مظلم',
              'بني غامق وذهبي'
            ),
            (
              ThemeMode.system,
              Icons.phone_android_outlined,
              'حسب الجهاز',
              'يتبع إعدادات موبايلك'
            ),
          ]) ...[
            Card(
                child: RadioListTile<ThemeMode>(
              value: m,
              groupValue: mode,
              activeColor: gold,
              onChanged: (v) {
                if (v != null) setTheme(v);
              },
              secondary: Container(
                  width: 48,
                  height: 48,
                  decoration: const BoxDecoration(
                      color: goldSoft, shape: BoxShape.circle),
                  child: Icon(icon, color: brownDark)),
              title: Text(title,
                  style: const TextStyle(
                      fontSize: 18, fontWeight: FontWeight.bold)),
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
class SpeedPage extends SectionPage {
  const SpeedPage({super.key, required super.client});
  @override
  State<SpeedPage> createState() => _SpeedState();
}

class _SpeedState extends State<SpeedPage> with SectionState {
  String ping = '—', down = '—', up = '—';
  bool running = false;
  @override
  void initState() {
    super.initState();
    loading = false;
  }

  Future<int> _timed(Future<void> Function() fn) async {
    final sw = Stopwatch()..start();
    await fn();
    return sw.elapsedMilliseconds;
  }

  Future<void> _run() async {
    setState(() {
      running = true;
      ping = down = up = '...';
      info = 'جاري قياس البينج...';
    });
    final http = HttpClient()..connectionTimeout = const Duration(seconds: 10);
    String mbps(int bytes, int ms) => ms <= 0
        ? '—'
        : '${(bytes * 8 / (ms / 1000) / 1e6).toStringAsFixed(1)} ميجابت/ث';
    try {
      // Ping: internet round-trip, router as fallback. Each phase is
      // independent so one failure never cancels the whole test.
      try {
        final pings = <int>[];
        for (var i = 0; i < 3; i++) {
          pings.add(await _timed(() async {
            final req = await http
                .getUrl(
                    Uri.parse('https://speed.cloudflare.com/__down?bytes=0'))
                .timeout(const Duration(seconds: 10));
            req.headers.set('User-Agent', 'Shabakty/1.0');
            final resp = await req.close().timeout(const Duration(seconds: 10));
            await resp.drain<void>();
          }));
        }
        pings.sort();
        if (mounted) setState(() => ping = '${pings[1]} مللي ثانية');
      } catch (_) {
        try {
          final ms = await _timed(() async {
            await client.http('GET', '/api/system/heartbeat', timeoutSec: 5);
          });
          if (mounted) setState(() => ping = '$ms مللي ثانية (للراوتر)');
        } catch (ex) {
          if (mounted) setState(() => ping = 'ما اتقاسش');
        }
      }
      // Download: stream up to 25 MB, stop after ~8 seconds of measuring.
      if (mounted) setState(() => info = 'جاري قياس سرعة التنزيل...');
      try {
        var bytes = 0;
        final sw = Stopwatch()..start();
        final req = await http
            .getUrl(
                Uri.parse('https://speed.cloudflare.com/__down?bytes=25000000'))
            .timeout(const Duration(seconds: 15));
        req.headers.set('User-Agent', 'Shabakty/1.0');
        final resp = await req.close().timeout(const Duration(seconds: 15));
        if (resp.statusCode >= 400)
          throw Exception('خادم الاختبار رد ${resp.statusCode}');
        await for (final chunk in resp.timeout(const Duration(seconds: 20))) {
          bytes += chunk.length;
          if (sw.elapsedMilliseconds > 8000) break;
        }
        if (mounted) setState(() => down = mbps(bytes, sw.elapsedMilliseconds));
      } catch (ex) {
        if (mounted) setState(() => down = 'ما اتقاستش');
      }
      // Upload: 5 MB with a hard timeout.
      if (mounted) setState(() => info = 'جاري قياس سرعة الرفع...');
      try {
        final payload = List<int>.filled(5000000, 65);
        final ums = await _timed(() async {
          final req = await http
              .postUrl(Uri.parse('https://speed.cloudflare.com/__up'))
              .timeout(const Duration(seconds: 15));
          req.headers.set('User-Agent', 'Shabakty/1.0');
          req.headers.set('Content-Type', 'application/octet-stream');
          req.contentLength = payload.length;
          req.add(payload);
          final resp = await req.close().timeout(const Duration(seconds: 30));
          await resp.drain<void>().timeout(const Duration(seconds: 10));
        });
        if (mounted) setState(() => up = mbps(payload.length, ums));
      } catch (ex) {
        if (mounted) setState(() => up = 'ما اتقاستش');
      }
      if (mounted) {
        setState(() => info = (down.contains('ميجابت') || up.contains('ميجابت'))
            ? '✅ خلص الاختبار. دوس الزر تاني لو عاوز تقيس من جديد.'
            : '⚠️ ما قدرناش نقيس السرعة دلوقتي. اتأكد إن النت شغال وجرّب تاني.');
      }
    } finally {
      http.close(force: true);
      if (mounted) setState(() => running = false);
    }
  }

  Widget _result(IconData icon, String title, String value) => Card(
      child: Padding(
          padding: const EdgeInsets.all(18),
          child: Row(children: [
            Container(
                width: 56,
                height: 56,
                decoration: const BoxDecoration(
                    color: goldSoft, shape: BoxShape.circle),
                child: Icon(icon, size: 30, color: brownDark)),
            const SizedBox(width: 16),
            Expanded(
                child: Text(title,
                    style: const TextStyle(
                        fontSize: 18, fontWeight: FontWeight.bold))),
            Text(value,
                style: const TextStyle(
                    fontSize: 18, fontWeight: FontWeight.bold, color: brown)),
          ])));

  @override
  Widget build(BuildContext context) => body('🚀 اختبار سرعة الشبكة', [
        _result(Icons.network_ping_outlined, 'البينج', ping),
        const SizedBox(height: 12),
        _result(Icons.download_outlined, 'سرعة التنزيل', down),
        const SizedBox(height: 12),
        _result(Icons.upload_outlined, 'سرعة الرفع', up),
        const SizedBox(height: 20),
        FilledButton.icon(
            onPressed: running ? null : _run,
            icon: running
                ? const SizedBox(
                    width: 20,
                    height: 20,
                    child: CircularProgressIndicator(
                        strokeWidth: 2, color: Colors.white))
                : const Icon(Icons.play_arrow),
            label: Text(running ? 'جاري الاختبار...' : 'ابدأ الاختبار')),
        const SizedBox(height: 12),
        const Text(
            'زر واحد بيقيس البينج والتنزيل والرفع، وبياخد حوالي نص دقيقة.',
            textAlign: TextAlign.center,
            style: TextStyle(color: brown)),
      ]);
}

// ---- Ping test ----
class PingPage extends SectionPage {
  const PingPage({super.key, required super.client});
  @override
  State<PingPage> createState() => _PingState();
}

class _PingState extends State<PingPage> with SectionState {
  final hostC = TextEditingController(text: '8.8.8.8');
  bool running = false;
  @override
  void initState() {
    super.initState();
    loading = false;
    info = 'اختبر زمن الاستجابة للراوتر أو لأي عنوان.';
  }

  Future<void> _run() async {
    setState(() {
      running = true;
      info = 'جاري الاختبار...';
    });
    final results = <String>[];
    Future<void> probe(String label, Future<void> Function() fn) async {
      final times = <int>[];
      for (var i = 0; i < 4; i++) {
        final sw = Stopwatch()..start();
        try {
          await fn();
          times.add(sw.elapsedMilliseconds);
        } catch (_) {}
      }
      results.add(times.isEmpty
          ? '$label: ما ردش ❌'
          : '$label: متوسط ${(times.reduce((a, b) => a + b) / times.length).toStringAsFixed(0)} مللي ثانية (${times.join('، ')})');
    }

    await probe('الراوتر',
        () => client.http('GET', '/api/system/heartbeat', timeoutSec: 5));
    final host = hostC.text.trim();
    if (host.isNotEmpty) {
      await probe(host, () async {
        final s =
            await Socket.connect(host, 53, timeout: const Duration(seconds: 3));
        s.destroy();
      });
    }
    if (mounted)
      setState(() {
        running = false;
        info = '📶 نتيجة Ping\n\n${results.join('\n')}';
      });
  }

  @override
  Widget build(BuildContext context) => body('📶 اختبار Ping', [
        TextField(
            controller: hostC,
            decoration:
                const InputDecoration(labelText: 'العنوان (مثال 8.8.8.8)')),
        const SizedBox(height: 12),
        FilledButton.icon(
            onPressed: running ? null : _run,
            icon: const Icon(Icons.network_ping_outlined),
            label: Text(running ? 'جاري الاختبار...' : 'ابدأ الاختبار')),
      ]);
}

// ---- Wi-Fi signal ----
class SignalPage extends SectionPage {
  const SignalPage({super.key, required super.client});
  @override
  State<SignalPage> createState() => _SignalState();
}

class _SignalState extends State<SignalPage> with SectionState {
  List<Map<String, dynamic>> devices = [];
  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    try {
      final data = client.parseAny(
          await client.http('GET', '/api/system/HostInfo', timeoutSec: 8));
      devices = findDeviceList(data);
      setInfo('📶 إشارة الواي فاي\nكل ما الرقم أقرب للصفر، الإشارة أقوى.');
    } catch (ex) {
      setInfo('ما قدرناش نقرأ الإشارة: ${client.shortErr(ex)}');
    }
  }

  String _quality(int r) => r >= -50
      ? 'ممتازة'
      : r >= -60
          ? 'جيدة جدًا'
          : r >= -70
              ? 'جيدة'
              : r >= -80
                  ? 'ضعيفة'
                  : 'ضعيفة جدًا';
  @override
  Widget build(BuildContext context) => body('📶 إشارة الواي فاي', [
        for (final d in devices) ...[
          Card(
              child: ListTile(
            leading: const Icon(Icons.wifi, color: brownDark, size: 30),
            title: Text(pick(d, ['hostname', 'name', 'host']).isEmpty
                ? 'جهاز'
                : pick(d, ['hostname', 'name', 'host'])),
            subtitle: Text(pick(d, ['rssi', 'signal']).isEmpty
                ? 'الإشارة مش ظاهرة'
                : '${pick(d, [
                        'rssi',
                        'signal'
                      ])} dBm — ${_quality(int.tryParse(pick(d, [
                          'rssi',
                          'signal'
                        ])) ?? -99)}'),
          )),
          const SizedBox(height: 8),
        ],
        FilledButton(
            onPressed: () {
              setState(() => loading = true);
              _load();
            },
            child: const Text('🔄 تحديث')),
      ]);
}

// ---- Access control / blocked list ----
class AccessPage extends SectionPage {
  const AccessPage({super.key, required super.client});
  @override
  State<AccessPage> createState() => _AccessState();
}

class _AccessState extends State<AccessPage> with SectionState {
  final macC = TextEditingController();
  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    final hit = await client
        .tryEndpoints(const [], ['macfilter', 'access', 'blacklist']);
    if (hit == null) {
      setInfo(
          '🛡️ التحكم في الوصول\n\nفلتر الحظر مش ظاهر من خدمات الراوتر اللي وصلنا لها لحد دلوقتي.\n'
          'الحظر يعمل على الواي فاي فقط، والأجهزة اللي بتستخدم MAC عشوائي قد تتجاوزه.\n'
          'اعمل فحص عميق من التشخيص، أو احظر من قسم الأجهزة المتصلة.');
    } else {
      setInfo('🛡️ التحكم في الوصول\n\n${pretty(hit.data)}');
    }
  }

  Future<void> _apply(bool block) async {
    final mac = macC.text.trim();
    if (mac.isEmpty) {
      setInfo('اكتب MAC الأول');
      return;
    }
    if (!await confirmDialog(context, block ? 'حظر جهاز' : 'إلغاء حظر',
        '${block ? 'هيتحظر' : 'هيتلغي حظر'} $mac. متأكد؟')) return;
    setState(() => loading = true);
    final eps = client.discoveredApis
        .where((e) => e.toLowerCase().contains('macfilter'))
        .toList();
    for (final ep in eps) {
      try {
        final resp = await client.writeTo(ep, {
          'MACAddress': mac,
          'Enable': block,
          'FilterMode': block ? 'Blacklist' : 'Off'
        });
        if (client.writeOk(resp)) {
          setInfo(block ? '🚫 اتحظر $mac ✅' : '↩️ اتلغى حظر $mac ✅');
          return;
        }
      } catch (_) {}
    }
    setInfo(
        'ما قدرناش ننفذ على الراوتر من هنا. اعمل فحص عميق من التشخيص وابعت سكرين شوت.');
  }

  @override
  Widget build(BuildContext context) => body('🛡️ التحكم في الوصول', [
        TextField(
            controller: macC,
            decoration: const InputDecoration(
                labelText: 'MAC الجهاز', hintText: 'AA:BB:CC:DD:EE:FF')),
        const SizedBox(height: 12),
        Row(children: [
          Expanded(
              child: FilledButton(
                  style: FilledButton.styleFrom(
                      backgroundColor: Colors.red.shade700),
                  onPressed: () => _apply(true),
                  child: const Text('🚫 حظر'))),
          const SizedBox(width: 8),
          Expanded(
              child: FilledButton(
                  style: FilledButton.styleFrom(
                      backgroundColor: Colors.green.shade700),
                  onPressed: () => _apply(false),
                  child: const Text('↩️ إلغاء حظر'))),
        ]),
        const SizedBox(height: 12),
        OutlinedButton(
            onPressed: () {
              setState(() => loading = true);
              _load();
            },
            child: const Text('🔄 تحديث قائمة المحظورين')),
      ]);
}

// ---- PPPoE ----
class PppoePage extends SectionPage {
  const PppoePage({super.key, required super.client});
  @override
  State<PppoePage> createState() => _PppoeState();
}

class _PppoeState extends State<PppoePage> with SectionState {
  final userC = TextEditingController();
  final passC = TextEditingController();
  Hit? hit;
  Map<String, dynamic>? obj;
  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    hit = await client.tryEndpoints(const [], ['pppoe', 'wan']);
    if (hit == null) {
      setInfo(
          '🔑 إعدادات PPPoE\n\nخدمة PPPoE مش ظاهرة من الراوتر لحد دلوقتي. اعمل فحص عميق من التشخيص.');
      return;
    }
    final all = <Map<String, dynamic>>[];
    collectObjects(hit!.data, all);
    for (final o in all) {
      final u = pick(o, ['pppoeusername', 'username', 'account']);
      if (u.isNotEmpty) {
        obj = o;
        userC.text = u;
        break;
      }
    }
    setInfo(
        '🔑 إعدادات PPPoE\n\nاسم مستخدم الإنترنت ظاهر تحت. كلمة المرور مش بتتعرض.');
  }

  Future<void> _save() async {
    if (hit == null || obj == null) {
      setInfo('مفيش خدمة PPPoE نقدر نعدل عليها دلوقتي.');
      return;
    }
    if (!await confirmDialog(context, 'تعديل PPPoE',
        'تغيير بيانات PPPoE غلط ممكن يقطع النت. متأكد؟')) return;
    setState(() => loading = true);
    try {
      final data = Map<String, dynamic>.from(obj!);
      final uk = findKey(data, ['pppoeusername', 'username', 'account']);
      final pk = findKey(data, ['pppoepassword', 'password']);
      if (uk != null) data[uk] = userC.text.trim();
      if (pk != null && passC.text.isNotEmpty) data[pk] = passC.text;
      final resp = await client.writeTo(hit!.ep, data);
      setInfo(client.writeOk(resp)
          ? '🔑 اتحفظت إعدادات PPPoE ✅'
          : 'التعديل ما تمش. رد الراوتر:\n$resp');
    } catch (ex) {
      setInfo('حصلت مشكلة: ${client.shortErr(ex)}');
    }
  }

  @override
  Widget build(BuildContext context) => body('🔑 إعدادات PPPoE', [
        TextField(
            controller: userC,
            decoration: const InputDecoration(labelText: 'اسم مستخدم PPPoE')),
        const SizedBox(height: 12),
        TextField(
            controller: passC,
            obscureText: true,
            decoration: const InputDecoration(
                labelText: 'كلمة مرور PPPoE (سيبها فاضية لو مش هتغيرها)')),
        const SizedBox(height: 12),
        FilledButton(onPressed: _save, child: const Text('✅ حفظ')),
        const SizedBox(height: 12),
        OutlinedButton(
            onPressed: () {
              setState(() => loading = true);
              _load();
            },
            child: const Text('🔄 تحديث')),
      ]);
}

// ---- Advanced ----
class AdvancedPage extends SectionPage {
  const AdvancedPage({super.key, required super.client});
  @override
  State<AdvancedPage> createState() => _AdvancedState();
}

class _AdvancedState extends State<AdvancedPage> with SectionState {
  @override
  void initState() {
    super.initState();
    loading = false;
    info = 'إعدادات متقدمة — مزود خدمة الإنترنت: تلقائي';
  }

  void _open(Widget page) => Navigator.of(context).push(MaterialPageRoute(
      builder: (_) =>
          Directionality(textDirection: TextDirection.rtl, child: page)));
  Future<void> _factory() async {
    if (!await confirmDialog(context, '⚠️ إعادة ضبط المصنع',
        'ده هيمسح كل إعدادات الراوتر ويرجعه زي ما جه من الشركة، والنت هيقطع لحد ما تظبطه من جديد. متأكد؟'))
      return;
    if (!await confirmDialog(context, 'تأكيد أخير',
        'آخر تأكيد: إعادة ضبط المصنع لا يمكن التراجع عنها.')) return;
    setState(() => loading = true);
    final eps = <String>[
      ...client.discoveredApis.where((e) {
        final l = e.toLowerCase();
        return l.contains('factory') ||
            l.contains('restore') ||
            l.contains('resetdefault');
      })
    ];
    for (final ep in eps) {
      try {
        final resp = await client.writeTo(ep, {});
        if (client.writeOk(resp)) {
          client.loggedIn = false;
          setInfo(
              'الراوتر بيرجع لضبط المصنع. استنى لحد ما يشتغل وظبطه من جديد.');
          return;
        }
      } catch (_) {}
    }
    setInfo(
        'ما قدرناش نوصل لخدمة ضبط المصنع من هنا، ومش هنخمن مسارات عشان ما نعملش حاجة غلط. '
        'اعمل فحص عميق من التشخيص، أو من صفحة الراوتر الأصلية.');
  }

  @override
  Widget build(BuildContext context) => body('⚙️ إعدادات متقدمة', [
        Card(
            child: ListTile(
                leading: const Icon(Icons.restart_alt, color: brownDark),
                title: const Text('إعادة تشغيل الراوتر'),
                onTap: () => _open(RebootPage(client: client)))),
        const SizedBox(height: 8),
        Card(
            child: ListTile(
                leading:
                    Icon(Icons.factory_outlined, color: Colors.red.shade700),
                title: const Text('إعادة ضبط المصنع'),
                subtitle: const Text('يمسح كل الإعدادات — بتأكيدين'),
                onTap: _factory)),
        const SizedBox(height: 8),
        Card(
            child: ListTile(
                leading: const Icon(Icons.speed, color: brownDark),
                title: const Text('اختبار السرعة'),
                onTap: () => _open(SpeedPage(client: client)))),
        const SizedBox(height: 8),
        Card(
            child: ListTile(
                leading:
                    const Icon(Icons.network_ping_outlined, color: brownDark),
                title: const Text('اختبار Ping'),
                onTap: () => _open(PingPage(client: client)))),
      ]);
}

// ---- Speed limit / TX power ----
class SpeedLimitPage extends SectionPage {
  const SpeedLimitPage({super.key, required super.client});
  @override
  State<SpeedLimitPage> createState() => _SpeedLimitState();
}

class _SpeedLimitState extends State<SpeedLimitPage> with SectionState {
  String mode = 'b/g/n';
  double power = 100;
  bool slowOnly = false;
  Hit? hit;
  Map<String, dynamic>? obj;
  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    hit = await client.tryEndpoints(RouterClient.wifiEps, ['wlan', 'wifi']);
    if (hit != null) {
      final all = <Map<String, dynamic>>[];
      collectObjects(hit!.data, all);
      for (final o in all) {
        if (findKey(o, ['txpower', 'power', 'standard', 'mode']) != null) {
          obj = o;
          break;
        }
      }
      final m = obj == null ? '' : pick(obj!, ['standard', 'mode', 'band']);
      if (m.isNotEmpty) mode = m;
      final pw = obj == null
          ? null
          : double.tryParse(pick(obj!, ['txpower', 'power']));
      if (pw != null && pw >= 20 && pw <= 100) power = pw;
    }
    setInfo('🚦 تحديد السرعة\nالمعيار الحالي: $mode\n'
        '${obj == null ? 'خانات المعيار وقوة الإرسال مش ظاهرة من الراوتر لحد دلوقتي؛ الحفظ هيوضح لو ما اتطبقش.' : ''}');
  }

  Future<void> _save() async {
    if (hit == null || obj == null) {
      setInfo(
          'الراوتر ما بعتش خانات تحديد السرعة/قوة الإرسال، فمش قادرين نطبقها من هنا. اعمل فحص عميق من التشخيص.');
      return;
    }
    setState(() => loading = true);
    try {
      final data = Map<String, dynamic>.from(obj!);
      final mk = findKey(data, ['standard', 'mode']);
      final pk = findKey(data, ['txpower', 'power']);
      if (mk != null) data[mk] = slowOnly ? 'b' : mode;
      if (pk != null) data[pk] = power.round();
      final resp = await client.writeTo(hit!.ep, data);
      setInfo(client.writeOk(resp)
          ? '🚦 اتحفظت الإعدادات ✅'
          : 'الحفظ ما تمش. رد الراوتر:\n$resp');
    } catch (ex) {
      setInfo('حصلت مشكلة: ${client.shortErr(ex)}');
    }
  }

  @override
  Widget build(BuildContext context) => body('🚦 تحديد السرعة', [
        Card(
            child: Padding(
                padding: const EdgeInsets.all(20),
                child: Column(children: [
                  const Icon(Icons.speed, size: 44, color: brownDark),
                  const SizedBox(height: 8),
                  Text(mode,
                      style: const TextStyle(
                          fontSize: 26, fontWeight: FontWeight.bold)),
                  const Text('معيار الواي فاي'),
                ]))),
        const SizedBox(height: 12),
        DropdownButtonFormField<String>(
            value: const ['b/g/n', 'b/g', 'g/n', 'n'].contains(mode)
                ? mode
                : 'b/g/n',
            decoration: const InputDecoration(labelText: 'المعيار'),
            items: const [
              DropdownMenuItem(
                  value: 'b/g/n', child: Text('b/g/n (سرعة كاملة)')),
              DropdownMenuItem(value: 'b/g', child: Text('b/g')),
              DropdownMenuItem(value: 'g/n', child: Text('g/n')),
              DropdownMenuItem(value: 'n', child: Text('n فقط')),
            ],
            onChanged: (v) => setState(() => mode = v ?? mode)),
        SwitchListTile(
            value: slowOnly,
            activeColor: gold,
            title: const Text('b فقط (بطيء)'),
            subtitle: const Text('يحدد السرعة لأبطأ معيار'),
            onChanged: (v) => setState(() => slowOnly = v)),
        const SizedBox(height: 8),
        Text('قوة الإرسال: ${power.round()}%',
            style: const TextStyle(fontSize: 17, fontWeight: FontWeight.bold)),
        Slider(
            value: power,
            min: 20,
            max: 100,
            divisions: 4,
            activeColor: gold,
            label: '${power.round()}%',
            onChanged: (v) => setState(() => power = v)),
        const Row(mainAxisAlignment: MainAxisAlignment.spaceBetween, children: [
          Text('20%'),
          Text('40%'),
          Text('60%'),
          Text('80%'),
          Text('100%')
        ]),
        const SizedBox(height: 16),
        FilledButton(onPressed: _save, child: const Text('💾 حفظ')),
      ]);
}
