import 'package:flutter/material.dart';

class ProgramDetailScreen extends StatelessWidget {
  final Map<String, dynamic> program;

  const ProgramDetailScreen({super.key, required this.program});

  @override
  Widget build(BuildContext context) {
    final exercises = program['exercises'] as List<dynamic>? ?? [];

    return Scaffold(
      appBar: AppBar(
        title: Text(program['name'] ?? 'Program'),
      ),
      body: exercises.isEmpty
          ? const Center(child: Text('No exercises in this program'))
          : ListView.builder(
              padding: const EdgeInsets.all(16),
              itemCount: exercises.length,
              itemBuilder: (context, index) {
                final ex = exercises[index];
                return Card(
                  margin: const EdgeInsets.only(bottom: 12),
                  child: Padding(
                    padding: const EdgeInsets.all(16),
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(
                          ex['exerciseName'] ?? '',
                          style: const TextStyle(
                            fontSize: 18,
                            fontWeight: FontWeight.bold,
                          ),
                        ),
                        const SizedBox(height: 8),
                        Row(
                          children: [
                            _buildChip('Sets', ex['sets']),
                            const SizedBox(width: 8),
                            _buildChip('Reps', ex['reps']),
                          ],
                        ),
                      ],
                    ),
                  ),
                );
              },
            ),
    );
  }

  Widget _buildChip(String label, int? value) {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 4),
      decoration: BoxDecoration(
        color: Colors.blue.shade100,
        borderRadius: BorderRadius.circular(16),
      ),
      child: Text(
        '$label: ${value ?? '-'}',
        style: const TextStyle(color: Colors.blue),
      ),
    );
  }
}