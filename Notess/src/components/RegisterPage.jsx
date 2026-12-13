import "./LoginPage.css";
import { registerUser } from "../authApi";
import { useState } from "react";

export default function RegisterPage({ onRegisterSuccess, onSwitchToLogin }) {
    const [username, setUsername] = useState("");
    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [confirmPassword, setConfirmPassword] = useState("");
    const [registerError, setRegisterError] = useState(null);
    const [isSubmitting, setIsSubmitting] = useState(false);

    const handleRegisterUser = async (e) => {
        e.preventDefault();
        setRegisterError(null);

        if (password.length < 6) {
            setRegisterError("Password must be at least 6 characters long.");
            return;
        }
        if (password !== confirmPassword) {
            setRegisterError("Passwords do not match.");
            return;
        }

        setIsSubmitting(true);
        try {
            await registerUser(username.trim(), email.trim(), password);
            onRegisterSuccess();
        } catch (error) {
            console.error("Registration failed: ", error);
            setRegisterError(
                error.response?.data?.message || "Something went wrong. Please try again."
            );
        } finally {
            setIsSubmitting(false);
        }
    };

    return (
        <div className="auth-page">
            <div className="auth-brand">Notess</div>

            <div className="auth-header">
                <h1>Create account</h1>
                <p>Sign up to start taking notes</p>
            </div>

            <div className="auth-card">
                <form className="auth-form" onSubmit={handleRegisterUser}>
                    <div className="auth-field">
                        <label htmlFor="username">Username</label>
                        <input
                            type="text" name="username" id="username"
                            placeholder="Your username" autoComplete="username" required
                            value={username} onChange={(e) => setUsername(e.target.value)}

                        />
                    </div>

                    <div className="auth-field">
                        <label htmlFor="email">Email address</label>
                        <input
                            type="email" name="email" id="email"
                            placeholder="you@example.com" autoComplete="email" required
                            value={email} onChange={(e) => setEmail(e.target.value)}
                            min={3}
                            max={254}
                        />
                    </div>

                    <div className="auth-field">
                        <label htmlFor="password">Password</label>
                        <input
                            type="password" name="password" id="password"
                            placeholder="Create a password" autoComplete="new-password" required
                            value={password} onChange={(e) => setPassword(e.target.value)}
                            min={6}
                            max={64}
                        />
                    </div>

                    <div className="auth-field">
                        <label htmlFor="confirmPassword">Confirm password</label>
                        <input
                            type="password" name="confirmPassword" id="confirmPassword"
                            placeholder="Repeat your password" autoComplete="new-password" required
                            value={confirmPassword} onChange={(e) => setConfirmPassword(e.target.value)}
                        />
                    </div>

                    {registerError && (
                        <div className="auth-error" role="alert">{registerError}</div>
                    )}

                    <button type="submit" className="auth-button" disabled={isSubmitting}>
                        {isSubmitting ? "Creating account..." : "Create account"}
                    </button>
                </form>

                <p className="auth-footer">
                    Already have an account?{" "}
                    <a href="#" onClick={(e) => { e.preventDefault(); onSwitchToLogin(); }}>
                        Sign in
                    </a>
                </p>
            </div>
        </div>
    );
}