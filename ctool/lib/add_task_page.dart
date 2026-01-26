import 'package:flutter/material.dart';
import 'package:firebase_database/firebase_database.dart';

class AddTaskPage extends StatefulWidget {
  const AddTaskPage({super.key});
  @override
  State<AddTaskPage> createState() => _AddTaskPageState();
}

class _AddTaskPageState extends State<AddTaskPage> {
  final _titleCtrl = TextEditingController();
  final _detailCtrl = TextEditingController();
  final _personCtrl = TextEditingController();
  final _deadlineCtrl = TextEditingController();
  String _priority = "Trung bình";

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: const Color(0xFFF5F7FA),
      appBar: AppBar(
        title: const Text("Thêm yêu cầu công việc mới", style: TextStyle(fontWeight: FontWeight.bold, fontSize: 18, color: Colors.white)),
        backgroundColor: const Color(0xFF673AB7),
        iconTheme: const IconThemeData(color: Colors.white),
      ),
      body: SingleChildScrollView(
        child: Column(
          children: [
            // PHẦN 1: NỘI DUNG (MÀU XANH DƯƠNG)
            _buildSection(
              title: "Thông tin, nội dung công việc",
              color: Colors.blue,
              icon: Icons.description,
              fields: [
                _buildTextField("Tiêu đề *", _titleCtrl),
                const SizedBox(height: 15),
                _buildTextField("Nội dung chi tiết", _detailCtrl, maxLines: 4),
                const SizedBox(height: 15),
                Row(
                  children: [
                    Expanded(child: _buildTextField("Mức độ ưu tiên", null, hint: _priority)),
                    const SizedBox(width: 10),
                    Expanded(child: _buildTextField("Deadline", _deadlineCtrl, hint: "dd/mm/yyyy")),
                  ],
                ),
              ],
            ),

            // PHẦN 2: TIẾP NHẬN (MÀU XANH LÁ)
            _buildSection(
              title: "Thông tin tiếp nhận và xử lý",
              color: Colors.green,
              icon: Icons.person_search,
              fields: [
                _buildTextField("Người tiếp nhận (thực hiện) *", _personCtrl),
                const SizedBox(height: 15),
                _buildTextField("Ghi chú chung", null, maxLines: 2),
              ],
            ),

            // NÚT THAO TÁC
            Padding(
              padding: const EdgeInsets.all(20.0),
              child: Row(
                children: [
                  Expanded(child: OutlinedButton(onPressed: () => Navigator.pop(context), child: const Text("Bỏ qua"))),
                  const SizedBox(width: 15),
                  Expanded(
                    child: ElevatedButton.icon(
                      onPressed: () {
                        FirebaseDatabase.instance.ref("congviec").push().set({
                          "title": _titleCtrl.text,
                          "assignee": _personCtrl.text,
                          "progress": 0,
                          "priority": _priority,
                          "requestCode": "CV${DateTime.now().millisecond.toString().padLeft(3, '0')}"
                        });
                        Navigator.pop(context);
                      },
                      icon: const Icon(Icons.save, color: Colors.white),
                      label: const Text("Lưu lại", style: TextStyle(color: Colors.white, fontWeight: FontWeight.bold)),
                      style: ElevatedButton.styleFrom(backgroundColor: Colors.green),
                    ),
                  ),
                ],
              ),
            )
          ],
        ),
      ),
    );
  }

  Widget _buildSection({required String title, required Color color, required IconData icon, required List<Widget> fields}) {
    return Container(
      margin: const EdgeInsets.all(12),
      decoration: BoxDecoration(color: Colors.white, borderRadius: BorderRadius.circular(12), boxShadow: [BoxShadow(color: Colors.black12, blurRadius: 4)]),
      child: Column(
        children: [
          Container(
            padding: const EdgeInsets.all(12),
            decoration: BoxDecoration(color: color, borderRadius: const BorderRadius.vertical(top: Radius.circular(12))),
            child: Row(children: [Icon(icon, color: Colors.white, size: 20), const SizedBox(width: 10), Text(title, style: const TextStyle(color: Colors.white, fontWeight: FontWeight.bold))]),
          ),
          Padding(padding: const EdgeInsets.all(16), child: Column(children: fields)),
        ],
      ),
    );
  }

  Widget _buildTextField(String label, TextEditingController? ctrl, {int maxLines = 1, String? hint}) {
    return TextField(
      controller: ctrl,
      maxLines: maxLines,
      decoration: InputDecoration(labelText: label, hintText: hint, border: const OutlineInputBorder()),
    );
  }
}