import 'package:flutter/material.dart';
import '../services/api_service.dart';

class LogSessionScreen extends StatefulWidget {
  final DateTime selectedDate;
  final VoidCallback onSave;

  const LogSessionScreen({super.key, required this.selectedDate, required this.onSave});

  @override
  State<LogSessionScreen> createState() => _LogSessionScreenState();
}

class _LogSessionScreenState extends State<LogSessionScreen> {
  final _api = ApiService();
  final _durationController = TextEditingController();
  final _notesController = TextEditingController();
  bool _isLoading = false;

  Future<void> _saveSession() async {
    setState(() => _isLoading = true);
    try {
      await _api.createSession({
        'date': widget.selectedDate.toIso8601String().split('T')[0],
        'durationMinutes': int.tryParse(_durationController.text),
        'notes': _notesController.text,
      });
      widget.onSave();
      if (mounted) {
        Navigator.of(context).pop();
      }
    } catch (e) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(content: Text('Error logging session')),
        );
      }
    } finally {
      if (mounted) {
        setState(() => _isLoading = false);
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Log Session'),
      ),
      body: Padding(
        padding: const EdgeInsets.all(16.0),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(
              'Date: ${widget.selectedDate.toIso8601String().split('T')[0]}',
              style: const TextStyle(fontSize: 16),
            ),
            const SizedBox(height: 16),
            TextField(
              controller: _durationController,
              decoration: const InputDecoration(
                labelText: 'Duration (minutes)',
                border: OutlineInputBorder(),
              ),
              keyboardType: TextInputType.number,
            ),
            const SizedBox(height: 16),
            TextField(
              controller: _notesController,
              decoration: const InputDecoration(
                labelText: 'Notes',
                border: OutlineInputBorder(),
              ),
              maxLines: 3,
            ),
            const SizedBox(height: 24),
            SizedBox(
              width: double.infinity,
              child: ElevatedButton(
                onPressed: _isLoading ? null : _saveSession,
                child: _isLoading
                    ? const CircularProgressIndicator()
                    : const Text('Save Session'),
              ),
            ),
          ],
        ),
      ),
    );
  }
}