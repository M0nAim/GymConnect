import 'package:flutter/material.dart';
import 'package:table_calendar/table_calendar.dart';
import '../services/api_service.dart';
import 'log_session_screen.dart';

class SessionsScreen extends StatefulWidget {
  const SessionsScreen({super.key});

  @override
  State<SessionsScreen> createState() => _SessionsScreenState();
}

class _SessionsScreenState extends State<SessionsScreen> {
  final _api = ApiService();
  List<dynamic> _sessions = [];
  DateTime _focusedDay = DateTime.now();
  DateTime? _selectedDay;
  Map<DateTime, List<dynamic>> _events = {};
  bool _isLoading = true;

  @override
  void initState() {
    super.initState();
    _loadSessions();
  }

  Future<void> _loadSessions() async {
    setState(() => _isLoading = true);
    try {
      final sessions = await _api.getSessions();
      final events = <DateTime, List<dynamic>>{};
      for (var session in sessions) {
        final date = DateTime.parse(session['date']);
        final normalized = DateTime(date.year, date.month, date.day);
        events[normalized] = [...(events[normalized] ?? []), session];
      }
      setState(() {
        _sessions = sessions;
        _events = events;
      });
    } catch (e) {
      // Handle error
    } finally {
      setState(() => _isLoading = false);
    }
  }

  List<dynamic> _getEventsForDay(DateTime day) {
    final normalized = DateTime(day.year, day.month, day.day);
    return _events[normalized] ?? [];
  }

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        TableCalendar(
          firstDay: DateTime.utc(2020, 1, 1),
          lastDay: DateTime.utc(2030, 12, 31),
          focusedDay: _focusedDay,
          selectedDayPredicate: (day) => isSameDay(_selectedDay, day),
          eventLoader: _getEventsForDay,
          onDaySelected: (selectedDay, focusedDay) {
            setState(() {
              _selectedDay = selectedDay;
              _focusedDay = focusedDay;
            });
          },
          calendarStyle: CalendarStyle(
            markerDecoration: const BoxDecoration(color: Colors.blue),
          ),
        ),
        const SizedBox(height: 16),
        Expanded(
          child: _isLoading
              ? const Center(child: CircularProgressIndicator())
              : ListView.builder(
                  padding: const EdgeInsets.all(16),
                  itemCount: _getEventsForDay(_focusedDay).length,
                  itemBuilder: (context, index) {
                    final session = _getEventsForDay(_focusedDay)[index];
                    return Card(
                      margin: const EdgeInsets.only(bottom: 8),
                      child: ListTile(
                        title: Text('${session['durationMinutes']} minutes'),
                        subtitle: Text(session['notes'] ?? ''),
                      ),
                    );
                  },
                ),
        ),
        FloatingActionButton(
          onPressed: () {
            Navigator.of(context).push(
              MaterialPageRoute(
                builder: (_) => LogSessionScreen(
                  selectedDate: _selectedDay ?? DateTime.now(),
                  onSave: _loadSessions,
                ),
              ),
            );
          },
          child: const Icon(Icons.add),
        ),
      ],
    );
  }
}