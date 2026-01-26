import 'package:flutter/material.dart';
import 'package:firebase_auth/firebase_auth.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'home_page.dart';

class LoginPage extends StatefulWidget {
  const LoginPage({super.key});
  @override
  State<LoginPage> createState() => _LoginPageState();
}

class _LoginPageState extends State<LoginPage> {
  final _emailCtrl = TextEditingController();
  final _passCtrl = TextEditingController();
  bool _remember = false;
  bool _loading = false;

  @override
  void initState() {
    super.initState();
    _loadCreds();
  }

  _loadCreds() async {
    final prefs = await SharedPreferences.getInstance();
    setState(() {
      _emailCtrl.text = prefs.getString('saved_email') ?? '';
      _passCtrl.text = prefs.getString('saved_password') ?? '';
      _remember = prefs.getBool('is_remembered') ?? false;
    });
  }

  _login() async {
    setState(() => _loading = true);
    try {
      await FirebaseAuth.instance.signInWithEmailAndPassword(email: _emailCtrl.text.trim(), password: _passCtrl.text.trim());
      final prefs = await SharedPreferences.getInstance();
      if (_remember) {
        await prefs.setString('saved_email', _emailCtrl.text.trim());
        await prefs.setString('saved_password', _passCtrl.text.trim());
        await prefs.setBool('is_remembered', true);
      } else { await prefs.clear(); }
      if (mounted) Navigator.pushReplacement(context, MaterialPageRoute(builder: (c) => const HomePage()));
    } catch (e) { ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(e.toString()))); }
    finally { if (mounted) setState(() => _loading = false); }
  }

  @override
  Widget build(BuildContext context) {
    const cyan = Color(0xFF00BCD4);
    return Scaffold(
      backgroundColor: Colors.white,
      body: SingleChildScrollView(
        padding: const EdgeInsets.symmetric(horizontal: 45),
        child: Column(
          children: [
            const SizedBox(height: 100),
            Image.asset('assets/logo.png', height: 180),
            const SizedBox(height: 60),
            TextField(controller: _emailCtrl, decoration: const InputDecoration(labelText: 'Username')),
            TextField(controller: _passCtrl, obscureText: true, decoration: const InputDecoration(labelText: 'Password')),
            Row(children: [Checkbox(value: _remember, onChanged: (v) => setState(() => _remember = v!), activeColor: cyan), const Text("Ghi nhớ")]),
            const SizedBox(height: 40),
            _loading ? const CircularProgressIndicator() : ElevatedButton(
              onPressed: _login,
              style: ElevatedButton.styleFrom(backgroundColor: cyan, shape: const StadiumBorder(), minimumSize: const Size(double.infinity, 52)),
              child: const Text("Sign In", style: TextStyle(color: Colors.white, fontSize: 18)),
            ),
          ],
        ),
      ),
    );
  }
}