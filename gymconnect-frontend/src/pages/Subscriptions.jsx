import { useEffect, useState } from 'react';
import { subscriptionAPI, memberAPI } from '../services/api';
import Layout from '../components/Layout';

export default function Subscriptions() {
  const [subscriptions, setSubscriptions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [activeTab, setActiveTab] = useState('ACTIVE');
  const [showModal, setShowModal] = useState(false);
  const [members, setMembers] = useState([]);
  const [formData, setFormData] = useState({ userId: '', startDate: '', endDate: '', price: '' });

  useEffect(() => {
    loadSubscriptions();
    loadMembers();
  }, [activeTab]);

  const loadSubscriptions = async () => {
    try {
      const response = await subscriptionAPI.getAll(activeTab);
      setSubscriptions(response.data);
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const loadMembers = async () => {
    try {
      const response = await memberAPI.getAll();
      setMembers(response.data);
    } catch (err) {
      console.error(err);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      await subscriptionAPI.create(formData);
      setShowModal(false);
      setFormData({ userId: '', startDate: '', endDate: '', price: '' });
      loadSubscriptions();
    } catch (err) {
      alert(err.response?.data?.message || 'Error creating subscription');
    }
  };

  const handleRenew = async (id) => {
    try {
      await subscriptionAPI.renew(id);
      loadSubscriptions();
    } catch (err) {
      alert(err.response?.data?.message || 'Error renewing subscription');
    }
  };

  return (
    <Layout>
      <div className="p-6">
        <div className="flex justify-between mb-4">
          <h1 className="text-2xl font-bold">Subscriptions</h1>
          <button onClick={() => setShowModal(true)} className="bg-primary text-white px-4 py-2 rounded">
            Add Subscription
          </button>
        </div>

        <div className="flex gap-2 mb-4">
          {['ACTIVE', 'EXPIRED', 'UNPAID'].map(tab => (
            <button
              key={tab}
              onClick={() => setActiveTab(tab)}
              className={`px-4 py-2 rounded ${activeTab === tab ? 'bg-primary text-white' : 'bg-gray-200'}`}
            >
              {tab}
            </button>
          ))}
        </div>

        <div className="bg-white rounded-lg shadow overflow-hidden">
          <table className="min-w-full">
            <thead className="bg-gray-50">
              <tr>
                <th className="px-6 py-3 text-left">Member</th>
                <th className="px-6 py-3 text-left">Start Date</th>
                <th className="px-6 py-3 text-left">End Date</th>
                <th className="px-6 py-3 text-left">Price</th>
                <th className="px-6 py-3 text-left">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y">
              {subscriptions.map(sub => (
                <tr key={sub.id}>
                  <td className="px-6 py-4">{sub.userName}</td>
                  <td className="px-6 py-4">{sub.startDate}</td>
                  <td className="px-6 py-4">{sub.endDate}</td>
                  <td className="px-6 py-4">${sub.price}</td>
                  <td className="px-6 py-4">
                    <button onClick={() => handleRenew(sub.id)} className="text-primary">Renew</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>

        {showModal && (
          <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center">
            <div className="bg-white p-6 rounded-lg w-96">
              <h2 className="text-xl font-bold mb-4">New Subscription</h2>
              <form onSubmit={handleSubmit}>
                <select
                  value={formData.userId}
                  onChange={(e) => setFormData({...formData, userId: Number(e.target.value)})}
                  className="w-full mb-3 p-2 border rounded"
                  required
                >
                  <option value="">Select Member</option>
                  {members.map(m => (
                    <option key={m.id} value={m.id}>{m.name}</option>
                  ))}
                </select>
                <input
                  type="date"
                  placeholder="Start Date"
                  value={formData.startDate}
                  onChange={(e) => setFormData({...formData, startDate: e.target.value})}
                  className="w-full mb-3 p-2 border rounded"
                  required
                />
                <input
                  type="date"
                  placeholder="End Date"
                  value={formData.endDate}
                  onChange={(e) => setFormData({...formData, endDate: e.target.value})}
                  className="w-full mb-3 p-2 border rounded"
                  required
                />
                <input
                  type="number"
                  placeholder="Price"
                  value={formData.price}
                  onChange={(e) => setFormData({...formData, price: e.target.value})}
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
      </div>
    </Layout>
  );
}