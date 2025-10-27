import { useEffect, useState } from 'react';
import React from 'react';
import { useNavigate } from 'react-router-dom';
import { LogOut } from 'lucide-react';
import { STORAGE_KEYS } from '../../config/constants';

const Logout = () => {
  const navigate = useNavigate();
  const [countdown, setCountdown] = useState(3);

  useEffect(() => {
    // Clear all authentication data
    const performLogout = () => {
      localStorage.removeItem(STORAGE_KEYS.AUTH_TOKEN);
      sessionStorage.removeItem(STORAGE_KEYS.JHI_AUTH_TOKEN);

      // Clear any other user-related data
      localStorage.removeItem('user');
      sessionStorage.removeItem('user');
    };

    // Perform logout immediately
    performLogout();

    // Countdown timer
    const timer = setInterval(() => {
      setCountdown((prev) => {
        if (prev <= 1) {
          clearInterval(timer);
          navigate('/login', { replace: true });
          return 0;
        }
        return prev - 1;
      });
    }, 1000);

    return () => clearInterval(timer);
  }, [navigate]);

  return (
    <div className="min-h-screen flex items-center justify-center bg-gradient-to-br from-blue-50 to-purple-50 px-4">
      <div className="max-w-md w-full bg-white rounded-2xl shadow-2xl p-8 text-center">
        {/* Icon */}
        <div className="mb-6 flex justify-center">
          <div className="w-20 h-20 bg-gradient-to-br from-blue-500 to-purple-600 rounded-full flex items-center justify-center animate-pulse">
            <LogOut size={40} className="text-white" />
          </div>
        </div>

        {/* Message */}
        <h1 className="text-3xl font-bold text-gray-800 mb-3">
          Logging Out...
        </h1>
        <p className="text-gray-600 mb-6">
          You have been successfully logged out from your account.
        </p>

        {/* Countdown */}
        <div className="mb-6">
          <div className="inline-flex items-center justify-center w-16 h-16 bg-blue-100 rounded-full">
            <span className="text-2xl font-bold text-blue-600">
              {countdown}
            </span>
          </div>
          <p className="text-sm text-gray-500 mt-3">
            Redirecting to login page in {countdown} second{countdown !== 1 ? 's' : ''}...
          </p>
        </div>

        {/* Manual redirect button */}
        <button
          onClick={() => navigate('/login', { replace: true })}
          className="w-full bg-gradient-to-r from-blue-500 to-purple-600 hover:from-blue-600 hover:to-purple-700 text-white font-semibold py-3 px-6 rounded-lg transition-all transform hover:scale-105 shadow-lg"
        >
          Go to Login Now
        </button>

        {/* Loading animation */}
        <div className="mt-8 flex justify-center space-x-2">
          <div className="w-2 h-2 bg-blue-500 rounded-full animate-bounce" style={{ animationDelay: '0ms' }}></div>
          <div className="w-2 h-2 bg-purple-500 rounded-full animate-bounce" style={{ animationDelay: '150ms' }}></div>
          <div className="w-2 h-2 bg-blue-500 rounded-full animate-bounce" style={{ animationDelay: '300ms' }}></div>
        </div>

        {/* Footer note */}
        <p className="mt-6 text-xs text-gray-500">
          Thank you for using Langleague! See you again soon. 👋
        </p>
      </div>
    </div>
  );
};

export default Logout;
