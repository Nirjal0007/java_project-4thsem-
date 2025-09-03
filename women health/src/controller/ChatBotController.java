package controller;

public class ChatBotController {

    public String reply(String msg) {
        if (msg == null || msg.trim().isEmpty()) return "Please type something.";
        String m = msg.toLowerCase();

        // ultra-simple rules; extend later
        if (m.contains("period pain") || m.contains("cramp")) {
            return "For period cramps: stay hydrated, gentle heat pad, light stretching. If pain is severe or unusual, consult a clinician.";
        }
        if (m.contains("pcos")) {
            return "PCOS info: regular check-ups, balanced diet, activity, track cycles. For diagnosis or treatment, please see a doctor.";
        }
        if (m.contains("mental") || m.contains("stress")) {
            return "Try breathing exercises (4-7-8), short walks, and journaling. Seek support if stress affects daily life.";
        }
        if (m.contains("hello") || m.contains("hi")) {
            return "Hi! I’m your Women’s Health helper. Ask me about general wellness or the app.";
        }
        return "I’m not a medical professional. For urgent or personal medical questions, please see a healthcare provider. What else can I help with?";
    }
}
