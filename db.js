const mongoose = require('mongoose');

let connected = false;
async function connectDB() {
  const uri = process.env.MONGO_URL;
  if (!uri) {
    console.log('MONGO_URL not set — running in MEMORY MODE (no database).');
    return null;
  }
  if (connected) return mongoose.connection;

  try {
    await mongoose.connect(uri, { serverSelectionTimeoutMS: 10000 });
    connected = true;
    console.log('MongoDB connected:', mongoose.connection.host);
    return mongoose.connection;
  } catch (err) {
    console.error('MongoDB connection error:', err.message);
    console.log('Continuing in MEMORY MODE (no database).');
    return null;
  }
}

module.exports = { connectDB };
