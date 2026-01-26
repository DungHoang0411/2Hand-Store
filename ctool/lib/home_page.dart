import 'package:flutter/material.dart';
import 'package:firebase_database/firebase_database.dart';
import 'add_task_page.dart';
import 'task_detail_page.dart';

class HomePage extends StatefulWidget {
  const HomePage({super.key});
  @override
  State<HomePage> createState() => _HomePageState();
}

class _HomePageState extends State<HomePage> {
  int _currentIndex = 1;
  final Color cyanColor = const Color(0xFF00BCD4); //

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: const Color(0xFFF0F2F5),
      appBar: AppBar(
        title: const Text("CTOOL WORK", style: TextStyle(fontWeight: FontWeight.bold, color: Colors.white, fontSize: 18)),
        backgroundColor: cyanColor,
        elevation: 0,
      ),
      body: _currentIndex == 1 ? _buildTaskList() : const Center(child: Text("Đang cập nhật...")),
      floatingActionButton: _currentIndex == 1
          ? FloatingActionButton(
        onPressed: () {
          // Chuyển trang thay vì hiện Dialog
          Navigator.push(context, MaterialPageRoute(builder: (context) => const AddTaskPage()));
        },
        backgroundColor: cyanColor,
        child: const Icon(Icons.add, color: Colors.white),
      )
          : null,
      bottomNavigationBar: BottomNavigationBar(
        currentIndex: _currentIndex,
        selectedItemColor: cyanColor,
        onTap: (i) => setState(() => _currentIndex = i),
        items: const [
          BottomNavigationBarItem(icon: Icon(Icons.home), label: "Diễn đàn"),
          BottomNavigationBarItem(icon: Icon(Icons.assignment), label: "Giao việc"),
          BottomNavigationBarItem(icon: Icon(Icons.person), label: "Cá nhân"),
        ],
      ),
    );
  }

  Widget _buildTaskList() {
    return StreamBuilder(
      stream: FirebaseDatabase.instance.ref("congviec").onValue,
      builder: (context, snapshot) {
        if (!snapshot.hasData || snapshot.data?.snapshot.value == null) {
          return const Center(child: CircularProgressIndicator());
        }

        final data = snapshot.data!.snapshot.value as Map<dynamic, dynamic>;
        List<Map<dynamic, dynamic>> tasks = [];
        data.forEach((key, value) {
          final task = Map<dynamic, dynamic>.from(value);
          task['id'] = key;
          tasks.add(task);
        });

        return ListView.builder(
          padding: const EdgeInsets.all(12),
          itemCount: tasks.length,
          itemBuilder: (context, index) => _buildDetailedTaskCard(tasks.reversed.toList()[index]),
        );
      },
    );
  }

  Widget _buildDetailedTaskCard(Map<dynamic, dynamic> task) {
    return GestureDetector(
      onTap: () => Navigator.push(context, MaterialPageRoute(builder: (context) => TaskDetailPage(taskId: task['id']))),
      child: Card(
        margin: const EdgeInsets.only(bottom: 12),
        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(8)),
        child: Padding(
          padding: const EdgeInsets.all(16.0),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Row(
                children: [
                  const CircleAvatar(radius: 18, backgroundColor: Colors.grey, child: Icon(Icons.person, color: Colors.white, size: 20)),
                  const SizedBox(width: 10),
                  Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Row(
                        children: [
                          const Text("Nguyễn Hoàng Dũng", style: TextStyle(fontWeight: FontWeight.bold, fontSize: 13)),
                          const SizedBox(width: 4),
                          Icon(Icons.check_circle, color: Colors.green.shade400, size: 14),
                        ],
                      ),
                      const Text("Dự án CMobile", style: TextStyle(color: Colors.grey, fontSize: 11)),
                    ],
                  ),
                ],
              ),
              Padding(
                padding: const EdgeInsets.symmetric(vertical: 10.0),
                child: Text(
                  task['title'] ?? "Giao việc mới",
                  style: const TextStyle(color: Color(0xFF5C6BC0), fontSize: 16, fontWeight: FontWeight.bold),
                ),
              ),
              Row(
                children: [
                  _badge("QUAN TRỌNG", Colors.blue.shade50, Colors.blue),
                  const SizedBox(width: 8),
                  Text("Mã: ${task['requestCode'] ?? "CV"}", style: const TextStyle(color: Colors.grey, fontSize: 12)),
                ],
              ),
              const Divider(height: 24, thickness: 0.5),
              Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  _iconLabel(Icons.calendar_today, "Yêu cầu: 05/01/2026", Colors.blue),
                  _iconLabel(Icons.access_time, "Hạn: 10/01/2026", Colors.red),
                ],
              ),
              const SizedBox(height: 8),
              Text("Người thực hiện: ${task['assignee'] ?? "Chưa rõ"}", style: const TextStyle(fontSize: 12, color: Colors.black87)),
            ],
          ),
        ),
      ),
    );
  }

  Widget _badge(String text, Color bg, Color textCol) {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 4),
      decoration: BoxDecoration(color: bg, borderRadius: BorderRadius.circular(12)),
      child: Text(text, style: TextStyle(color: textCol, fontSize: 10, fontWeight: FontWeight.bold)),
    );
  }

  Widget _iconLabel(IconData icon, String text, Color col) {
    return Row(
      children: [
        Icon(icon, size: 12, color: col),
        const SizedBox(width: 4),
        Text(text, style: TextStyle(color: col, fontSize: 11, fontWeight: FontWeight.w500)),
      ],
    );
  }
}
// Thêm widget này vào cùng file home_page.dart hoặc file mới
Widget _buildProfileTab() {
  final user = FirebaseAuth.instance.currentUser;
  return StreamBuilder(
    stream: FirebaseDatabase.instance.ref("Users/${user?.uid}").onValue,
    builder: (context, snapshot) {
      if (!snapshot.hasData || snapshot.data?.snapshot.value == null) return const Center(child: CircularProgressIndicator());
      final data = snapshot.data!.snapshot.value as Map;

      return Padding(
        padding: const EdgeInsets.all(24.0),
        child: Column(
          children: [
            const CircleAvatar(radius: 50, backgroundColor: Color(0xFF00BCD4), child: Icon(Icons.person, size: 50, color: Colors.white)),
            const SizedBox(height: 16),
            Text(data['fullName'], style: const TextStyle(fontSize: 22, fontWeight: FontWeight.bold)),
            Text("MSSV: ${data['mssv']}", style: const TextStyle(color: Colors.grey)),
            const SizedBox(height: 32),
            Card(
              child: ListTile(
                leading: const Icon(Icons.email, color: Color(0xFF00BCD4)),
                title: const Text("Email"),
                subtitle: Text(user?.email ?? ""),
              ),
            ),
            const Spacer(),
            SizedBox(
              width: double.infinity,
              child: OutlinedButton(
                onPressed: () => FirebaseAuth.instance.signOut(),
                style: OutlinedButton.styleFrom(foregroundColor: Colors.red, side: const BorderSide(color: Colors.red)),
                child: const Text("ĐĂNG XUẤT"),
              ),
            )
          ],
        ),
      );
    },
  );
}