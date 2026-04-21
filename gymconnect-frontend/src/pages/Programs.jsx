import { useEffect, useState } from 'react';
import { programAPI, exerciseAPI } from '../services/api';
import Layout from '../components/Layout';

export default function Programs() {
  const [programs, setPrograms] = useState([]);
  const [exercises, setExercises] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showModal, setShowModal] = useState(false);
  const [showExerciseModal, setShowExerciseModal] = useState(false);
  const [formData, setFormData] = useState({ name: '', description: '' });
  const [selectedProgram, setSelectedProgram] = useState(null);
  const [programExercises, setProgramExercises] = useState([]);

  useEffect(() => {
    loadPrograms();
    loadExercises();
  }, []);

  const loadPrograms = async () => {
    try {
      const response = await programAPI.getAll();
      setPrograms(response.data);
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const loadExercises = async () => {
    try {
      const response = await exerciseAPI.getAll();
      setExercises(response.data);
    } catch (err) {
      console.error(err);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      await programAPI.create(formData);
      setShowModal(false);
      setFormData({ name: '', description: '' });
      loadPrograms();
    } catch (err) {
      alert(err.response?.data?.message || 'Error creating program');
    }
  };

  const handleAddExercises = async (e) => {
    e.preventDefault();
    try {
      await programAPI.addExercises(selectedProgram.id, { exercises: programExercises });
      setShowExerciseModal(false);
      setSelectedProgram(null);
      setProgramExercises([]);
      loadPrograms();
    } catch (err) {
      alert(err.response?.data?.message || 'Error adding exercises');
    }
  };

  const handleDelete = async (id) => {
    if (confirm('Are you sure?')) {
      await programAPI.delete(id);
      loadPrograms();
    }
  };

  const openExerciseModal = (program) => {
    setSelectedProgram(program);
    setShowExerciseModal(true);
  };

  const addExerciseToProgram = (exerciseId) => {
    setProgramExercises([...programExercises, { exerciseId, sets: 3, reps: 10, orderIndex: programExercises.length }]);
  };

  return (
    <Layout>
      <div className="p-6">
        <div className="flex justify-between mb-4">
          <h1 className="text-2xl font-bold">Programs</h1>
          <button onClick={() => setShowModal(true)} className="bg-primary text-white px-4 py-2 rounded">
            Add Program
          </button>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
          {programs.map(program => (
            <div key={program.id} className="bg-white p-4 rounded-lg shadow">
              <h3 className="text-lg font-semibold">{program.name}</h3>
              <p className="text-gray-500 text-sm mb-2">{program.description}</p>
              <p className="text-sm text-gray-500">Coach: {program.coachName}</p>
              <p className="text-sm text-gray-500">Exercises: {program.exercises?.length || 0}</p>
              <div className="flex gap-2 mt-4">
                <button onClick={() => openExerciseModal(program)} className="text-primary text-sm">Add Exercises</button>
                <button onClick={() => handleDelete(program.id)} className="text-red-500 text-sm">Delete</button>
              </div>
            </div>
          ))}
        </div>

        {showModal && (
          <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center">
            <div className="bg-white p-6 rounded-lg w-96">
              <h2 className="text-xl font-bold mb-4">New Program</h2>
              <form onSubmit={handleSubmit}>
                <input
                  type="text"
                  placeholder="Name"
                  value={formData.name}
                  onChange={(e) => setFormData({...formData, name: e.target.value})}
                  className="w-full mb-3 p-2 border rounded"
                  required
                />
                <textarea
                  placeholder="Description"
                  value={formData.description}
                  onChange={(e) => setFormData({...formData, description: e.target.value})}
                  className="w-full mb-3 p-2 border rounded"
                />
                <div className="flex justify-end gap-2">
                  <button type="button" onClick={() => setShowModal(false)} className="px-4 py-2 border rounded">Cancel</button>
                  <button type="submit" className="px-4 py-2 bg-primary text-white rounded">Save</button>
                </div>
              </form>
            </div>
          </div>
        )}

        {showExerciseModal && (
          <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center">
            <div className="bg-white p-6 rounded-lg w-96 max-h-[80vh] overflow-y-auto">
              <h2 className="text-xl font-bold mb-4">Add Exercises to {selectedProgram?.name}</h2>
              <div className="mb-4">
                <h3 className="font-semibold mb-2">Available Exercises</h3>
                <div className="space-y-2">
                  {exercises.map(ex => (
                    <div key={ex.id} className="flex justify-between items-center p-2 bg-gray-50 rounded">
                      <span>{ex.name}</span>
                      <button onClick={() => addExerciseToProgram(ex.id)} className="text-primary text-sm">Add</button>
                    </div>
                  ))}
                </div>
              </div>
              <div className="mb-4">
                <h3 className="font-semibold mb-2">Selected Exercises</h3>
                {programExercises.map((pe, idx) => (
                  <div key={idx} className="flex gap-2 mb-2">
                    <span className="flex-1">Exercise ID: {pe.exerciseId}</span>
                    <input
                      type="number"
                      placeholder="Sets"
                      value={pe.sets}
                      onChange={(e) => {
                        const updated = [...programExercises];
                        updated[idx].sets = Number(e.target.value);
                        setProgramExercises(updated);
                      }}
                      className="w-16 p-1 border rounded"
                    />
                    <input
                      type="number"
                      placeholder="Reps"
                      value={pe.reps}
                      onChange={(e) => {
                        const updated = [...programExercises];
                        updated[idx].reps = Number(e.target.value);
                        setProgramExercises(updated);
                      }}
                      className="w-16 p-1 border rounded"
                    />
                  </div>
                ))}
              </div>
              <div className="flex justify-end gap-2">
                <button onClick={() => setShowExerciseModal(false)} className="px-4 py-2 border rounded">Cancel</button>
                <button onClick={handleAddExercises} className="px-4 py-2 bg-primary text-white rounded">Save</button>
              </div>
            </div>
          </div>
        )}
      </div>
    </Layout>
  );
}