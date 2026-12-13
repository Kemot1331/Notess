import "./LoginPage.css";
import { loginUser } from "../authApi";
import { useState } from "react";

export default function LoginPage({ onLoginSuccess, onSwitchToRegister }) {
    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [loginError, setLoginError] = useState(null);
    const [isSubmitting, setIsSubmitting] = useState(false);

    const handleLoginUser = async (e) => {
        e.preventDefault();
        setLoginError(null);
        setIsSubmitting(true);
        try {
            const response = await loginUser(email.trim(), password);
            localStorage.setItem("token", response.token);
            localStorage.setItem("username", response.user.username);
            onLoginSuccess(response.user.username);
        } catch (error) {
            console.error("Login failed: ", error);
            setLoginError(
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
                <h1>Welcome back!</h1>
                <p>Sign in to your notes</p>
            </div>

            <div className="auth-card">
                <form className="auth-form" onSubmit={handleLoginUser}>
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
                            placeholder="Enter your password" autoComplete="current-password" required
                            value={password} onChange={(e) => setPassword(e.target.value)}
                            min={6}
                            max={64}
                        />
                    </div>

                    {loginError && (
                        <div className="auth-error" role="alert">{loginError}</div>
                    )}

                    <button type="submit" className="auth-button" disabled={isSubmitting}>
                        {isSubmitting ? "Signing in..." : "Sign in"}
                    </button>
                </form>

                <p className="auth-footer">
                    Don't have an account?{" "}
                    <a href="#" onClick={(e) => { e.preventDefault(); onSwitchToRegister(); }}>
                        Create account
                    </a>
                </p>
            </div>
        </div>
    );
}