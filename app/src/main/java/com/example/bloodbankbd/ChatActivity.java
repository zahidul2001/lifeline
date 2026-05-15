package com.example.bloodbankbd;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

public class ChatActivity extends AppCompatActivity {

    private RecyclerView rvChatMessages;
    private EditText etMessage;
    private MaterialButton btnSend;
    private LinearLayout typingIndicator;
    private ChatAdapter chatAdapter;
    private List<ChatMessage> messageList;
    private Handler mainHandler = new Handler(Looper.getMainLooper());
    private Random random = new Random();

    // Track last response for each question type to avoid repetition
    private Map<String, Integer> lastResponseIndex = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        initViews();
        setupBackButton();
        setupChatRecyclerView();
        setupSendButton();
        addWelcomeMessage();
    }

    private void initViews() {
        rvChatMessages = findViewById(R.id.rvChatMessages);
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);
        typingIndicator = findViewById(R.id.typingIndicator);
    }

    private void setupBackButton() {
        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());
    }

    private void setupChatRecyclerView() {
        messageList = new ArrayList<>();
        chatAdapter = new ChatAdapter(messageList);
        rvChatMessages.setLayoutManager(new LinearLayoutManager(this));
        rvChatMessages.setAdapter(chatAdapter);
    }

    private void setupSendButton() {
        btnSend.setOnClickListener(v -> sendMessage());
    }

    private void addWelcomeMessage() {
        String welcomeText = "👋 Hello! I'm LifeLine AI Assistant.\n\n" +
                "Ask me anything about:\n" +
                "• Blood donation 🩸\n" +
                "• Hospitals & clinics 🏥\n" +
                "• Emergency services 🚑\n" +
                "• Medicines & pharmacy 💊\n" +
                "• Blood groups & compatibility\n\n" +
                "What would you like to know?";

        ChatMessage welcomeMsg = new ChatMessage(welcomeText, false, getCurrentTime());
        messageList.add(welcomeMsg);
        chatAdapter.notifyItemInserted(messageList.size() - 1);
    }

    private void sendMessage() {
        String userMessage = etMessage.getText().toString().trim();
        if (TextUtils.isEmpty(userMessage)) {
            return;
        }

        // Add user message
        ChatMessage userMsg = new ChatMessage(userMessage, true, getCurrentTime());
        messageList.add(userMsg);
        chatAdapter.notifyItemInserted(messageList.size() - 1);
        rvChatMessages.scrollToPosition(messageList.size() - 1);

        etMessage.setText("");

        // Show typing indicator
        typingIndicator.setVisibility(View.VISIBLE);
        rvChatMessages.scrollToPosition(messageList.size() - 1);

        // Simulate typing delay then respond
        mainHandler.postDelayed(() -> {
            typingIndicator.setVisibility(View.GONE);
            String response = getSmartResponse(userMessage);
            addBotMessage(response);
        }, 1000 + random.nextInt(500));
    }

    private String getSmartResponse(String question) {
        String lowerQ = question.toLowerCase().trim();

        // Detect question type
        if (lowerQ.contains("blood") && (lowerQ.contains("donate") || lowerQ.contains("donor") || lowerQ.contains("দান"))) {
            return getBloodDonationResponse();
        }
        else if ((lowerQ.contains("blood group") || lowerQ.contains("compatible") || lowerQ.contains("মিল"))) {
            return getBloodCompatibilityResponse();
        }
        else if (lowerQ.contains("emergency") || lowerQ.contains("ambulance") || lowerQ.contains("জরুরি") || lowerQ.contains("সস") || lowerQ.contains("999")) {
            return getEmergencyResponse();
        }
        else if (lowerQ.contains("hospital") || lowerQ.contains("clinic") || lowerQ.contains("হাসপাতাল")) {
            return getHospitalResponse();
        }
        else if (lowerQ.contains("medicine") || lowerQ.contains("pharmacy") || lowerQ.contains("ঔষধ") || lowerQ.contains("ওষুধ")) {
            return getMedicineResponse();
        }
        else if (lowerQ.matches(".*\\b(hi|hello|hey|assalamualaikum|salam|হ্যালো|সালাম)\\b.*")) {
            return getGreetingResponse();
        }
        else if (lowerQ.contains("thank") || lowerQ.contains("ধন্যবাদ")) {
            return getThanksResponse();
        }
        else if (lowerQ.contains("benefit") || lowerQ.contains("লাভ") || lowerQ.contains("উপকার")) {
            return getBenefitResponse();
        }
        else if (lowerQ.contains("eligible") || lowerQ.contains("যোগ্য") || lowerQ.contains("পারব")) {
            return getEligibilityResponse();
        }
        else if (lowerQ.contains("process") || lowerQ.contains("পদ্ধতি") || lowerQ.contains("কিভাবে")) {
            return getProcessResponse();
        }
        else if (lowerQ.contains("bye") || lowerQ.contains("goodbye") || lowerQ.contains("বিদায়")) {
            return getByeResponse();
        }
        else {
            return getDefaultResponse();
        }
    }

    private String getBloodDonationResponse() {
        String[] responses = {
                "🩸 **Blood Donation Requirements in Bangladesh:**\n• Age: 18-60 years\n• Weight: Minimum 50 kg\n• Hemoglobin: 12.5+ g/dL\n• Last donation: 90+ days ago (men), 120+ days (women)\n• No cold, flu, or fever\n\nVisit our Donors page to register! 🩸",

                "🩸 **Did you know?** A single blood donation can save up to 3 lives! The donation process takes only 10-15 minutes. You can donate every 3-4 months. Be a hero today! 💪",

                "🩸 **Before donating blood:**\n✅ Eat a healthy meal\n✅ Drink plenty of water\n✅ Get good sleep\n❌ Avoid oily/fatty foods\n❌ Don't donate on empty stomach\n\n**After donation:** Rest 15 min, drink fluids, avoid heavy lifting for 24 hours.",

                "🩸 **Where to donate blood in Bangladesh?**\n• Govt. blood banks\n• Red Crescent Society\n• Major hospitals\n• Our app lists verified donors\n\nGo to Donors page to find nearby donation centers! 📍",

                "🩸 **Common Myths BUSTED:**\n❌ Myth: Donating blood weakens you\n✅ Fact: Body replaces blood within 24-48 hours\n❌ Myth: It's painful\n✅ Fact: Just a small pinch\n❌ Myth: Takes too long\n✅ Fact: Only 30-45 minutes total"
        };
        return getUniqueResponse("donation", responses);
    }

    private String getBloodCompatibilityResponse() {
        String[] responses = {
                "🩸 **Blood Type Compatibility:**\n\n• **O-** → Universal Donor (can give to ALL)\n• **AB+** → Universal Recipient (can receive from ALL)\n• **O+** → Can give to O+, A+, B+, AB+\n• **A+** → Can give to A+, AB+\n• **B+** → Can give to B+, AB+\n• **A-** → Can give to A-, A+, AB-, AB+\n• **B-** → Can give to B-, B+, AB-, AB+\n• **AB-** → Can give to AB-, AB+\n\nNeed help finding a specific type?",

                "🩸 **Blood Type Facts:**\n• Most common worldwide: O+ (37%)\n• Most common in Bangladesh: O+ (35%)\n• Rarest worldwide: AB- (0.5%)\n• Most needed for emergencies: O-\n• Universal Donor: O-\n• Universal Recipient: AB+\n\nWhat's your blood type?",

                "🩸 **Quick Compatibility Guide:**\n\nIf you have O- blood, YOU ARE A SUPERHERO! Your blood can save anyone in emergency. Please consider donating regularly.\n\nIf you have AB+ blood, you can receive from ALL types!\n\nEvery blood type is valuable and needed! 🙏",

                "🩸 **Blood Type Distribution in Bangladesh:**\n• O+ → 35%\n• A+ → 25%\n• B+ → 20%\n• AB+ → 10%\n• O- → 5%\n• A- → 3%\n• B- → 1.5%\n• AB- → 0.5%\n\nO- is most critical during emergencies!"
        };
        return getUniqueResponse("compatibility", responses);
    }

    private String getEmergencyResponse() {
        String[] responses = {
                "🚨 **EMERGENCY NUMBERS (Bangladesh):**\n\n📞 National Emergency: **999**\n📞 Police: **100**\n📞 Fire Service: **101**\n📞 Ambulance: **102**\n📞 Blood Bank Helpline: **01712345678**\n\n**Save these numbers in your phone NOW!** 📱",

                "🚑 **Sylhet Ambulance Services (24/7):**\n• Central Ambulance: **999**\n• Red Crescent: **01777777777**\n• Mount Adora Hospital: **01712345678**\n• Shahjalal Hospital: **01812345678**\n• Life Line Ambulance: **01911223344**\n\nGo to Urgent page for more! 🚨",

                "🚑 **Dhaka Ambulance Services:**\n• Central Emergency: **999**\n• Square Hospital: **01712345678**\n• Apollo Hospital: **01812345678**\n• United Hospital: **01912345678**\n• Police Control: **100**\n\nAlways call 999 for medical emergencies first!",

                "🚨 **What to do in a medical emergency?**\n1️⃣ Stay calm\n2️⃣ Call 999 immediately\n3️⃣ Provide clear location\n4️⃣ Describe the situation\n5️⃣ Follow operator instructions\n6️⃣ Don't move the person unless necessary\n\nOur Urgent page shows nearby hospitals! 🏥",

                "🚨 **First Aid Tips:**\n• For bleeding: Apply direct pressure\n• For burns: Cool with running water (15 min)\n• For fainting: Lay person down, elevate legs\n• For heart attack: Call 999, chew aspirin if available\n• For choking: Perform Heimlich maneuver\n\nAlways call 999 for professional help!"
        };
        return getUniqueResponse("emergency", responses);
    }

    private String getHospitalResponse() {
        String[] responses = {
                "🏥 **Top Hospitals in Sylhet:**\n• Mount Adora Hospital: 01712345678\n• Shahjalal Hospital: 01812345678\n• Sylhet MAG Osmani Medical College\n• Popular Medical Center\n• Red Crescent Hospital\n\nGo to Urgent → SOS tab to see nearby hospitals! 📍",

                "🏥 **Top Hospitals in Dhaka:**\n• Square Hospital\n• Apollo Hospital\n• United Hospital\n• Popular Medical College\n• Bangladesh Specialized Hospital\n\nUse our Urgent page to find hospitals near you! 🏥",

                "🏥 **How to find nearby hospitals:**\n1. Open LifeLine app\n2. Go to Urgent page\n3. Tap SOS tab\n4. Enable location permission\n5. See hospitals sorted by distance\n6. Call directly from app!\n\n📍 Your location helps us find the closest hospital!",

                "🏥 **Private vs Govt Hospitals:**\n\n**Government Hospitals:** Lower cost, longer wait time\n**Private Hospitals:** Higher cost, quicker service, better facilities\n\nBoth provide emergency services. For serious emergencies, go to the nearest hospital regardless! 🚑"
        };
        return getUniqueResponse("hospital", responses);
    }

    private String getMedicineResponse() {
        String[] responses = {
                "💊 **Find Medicines on LifeLine:**\n• Go to Pharma page\n• Search by medicine name\n• Filter by company (Square, Beximco, Incepta)\n• Check price and stock status\n• Add to cart for purchase\n\nComing soon: Home delivery! 🚚",

                "💊 **Popular Medicines in Bangladesh:**\n• Napa (Paracetamol) - Pain/fever\n• Seclo (Omeprazole) - Acidity\n• Fexo (Fexofenadine) - Allergy\n• Ace (Ramipril) - Blood pressure\n• Cef-3 (Cefixime) - Antibiotic\n\nAlways take medicine as prescribed by doctor! 👨‍⚕️",

                "💊 **Medicine Safety Tips:**\n✅ Take as prescribed\n✅ Check expiry date\n✅ Store in cool, dry place\n✅ Keep away from children\n❌ Don't share prescription meds\n❌ Don't self-medicate antibiotics\n❌ Don't crush/break capsules without asking doctor"
        };
        return getUniqueResponse("medicine", responses);
    }

    private String getGreetingResponse() {
        String[] responses = {
                "👋 Assalamu Alaikum! Welcome to LifeLine AI Assistant. How can I help you today? You can ask about blood donation, hospitals, medicines, or emergencies!",

                "👋 Hello! 👋 Welcome back! Ready to save lives? Ask me anything about blood donation, hospital locations, or emergency services. I'm here 24/7! 💪",

                "👋 Hey there! 🌟 Great to see you! Need help with blood donation, finding hospitals, or emergency numbers? Just ask away! 🩸",

                "👋 Hi! 💙 Welcome to LifeLine - Your blood donation and emergency response partner. What can I help you with today?"
        };
        return getUniqueResponse("greeting", responses);
    }

    private String getThanksResponse() {
        String[] responses = {
                "🙏 You're very welcome! Remember, every blood donation can save up to 3 lives. Stay healthy and keep helping others! 💪🩸",

                "🙏 Happy to help! Together we can save lives. Is there anything else I can assist you with? 😊",

                "🙏 Thank you for using LifeLine! Your one donation could be someone's second chance at life. You're a hero! 🦸‍♂️🦸‍♀️",

                "🙏 My pleasure! Don't forget to check our Donors page if you want to register as a blood donor. Every drop counts! ❤️"
        };
        return getUniqueResponse("thanks", responses);
    }

    private String getBenefitResponse() {
        String[] responses = {
                "💪 **Health Benefits of Blood Donation:**\n• Reduces heart disease risk by 30%\n• Burns up to 650 calories\n• Free health screening (BP, hemoglobin, diseases)\n• Produces new blood cells\n• Reduces iron overload\n• SAVES LIVES - PRICELESS! ❤️",

                "💪 **Why should you donate blood?**\n1. You save up to 3 lives per donation\n2. Free health checkup\n3. Reduces cancer risk\n4. Improves heart health\n5. You feel great helping others\n\nPlus, you get snacks! 🍪🥤",

                "💪 **Psychological Benefits:**\n• Sense of purpose\n• Community connection\n• Reduced stress\n• Increased happiness\n\n**Physical Benefits:**\n• Lower blood pressure\n• Better cholesterol levels\n• Reduced heart attack risk"
        };
        return getUniqueResponse("benefit", responses);
    }

    private String getEligibilityResponse() {
        String[] responses = {
                "✅ **Blood Donation Eligibility Checklist:**\n\n✓ Age: 18-60 years\n✓ Weight: Minimum 50 kg\n✓ Hemoglobin: 12.5+ g/dL\n✓ Healthy and feeling well\n✓ No cold/flu/fever in last 7 days\n✓ No new tattoo/piercing in last 6 months\n✓ No surgery in last 6 months\n\nDo you meet all criteria?",

                "✅ **Who CANNOT donate blood:**\n❌ HIV positive or at risk\n❌ Hepatitis B or C\n❌ Malaria (within 1 year)\n❌ Drug addiction\n❌ Pregnancy/breastfeeding\n❌ Recent dental work (72 hours)\n❌ Low hemoglobin\n\nWhen in doubt, consult a doctor first! 👨‍⚕️",

                "✅ **Good news!** Most healthy adults can donate blood. Even if you can't donate, you can still help by:\n• Sharing urgent requests\n• Transporting donors\n• Spreading awareness\n• Organizing donation camps\n\nEvery help matters! 🙏"
        };
        return getUniqueResponse("eligibility", responses);
    }

    private String getProcessResponse() {
        String[] responses = {
                "📋 **Blood Donation Process (30-45 minutes):**\n\n1️⃣ **Registration** (5 min) - Fill form, show ID\n2️⃣ **Health Check** (10 min) - BP, pulse, hemoglobin\n3️⃣ **Donation** (5-10 min) - 450ml blood collected\n4️⃣ **Rest & Refresh** (15 min) - Rest, drink juice, eat snacks\n5️⃣ **You're a HERO!** 🦸‍♂️\n\nSafe, sterile, and simple!",

                "📋 **What happens during donation:**\n• Lie down on comfortable bed\n• Arm cleaned with antiseptic\n• New sterile needle inserted (small pinch!)\n• Blood flows into bag (450ml)\n• Pressure bandage applied when done\n\nYou can read, watch phone, or relax during donation! 📱",

                "📋 **After donation - DO's ✅ and DON'Ts ❌**\n\n✅ DO:\n• Rest for 15 minutes\n• Drink plenty of fluids\n• Eat iron-rich foods\n• Keep bandage on for 4 hours\n\n❌ DON'T:\n• Smoke for 2 hours\n• Drink alcohol for 24 hours\n• Heavy lifting for 24 hours\n• Strenuous exercise for 24 hours"
        };
        return getUniqueResponse("process", responses);
    }

    private String getByeResponse() {
        String[] responses = {
                "👋 Goodbye! Stay healthy and consider becoming a blood donor. Remember: One donation can save three lives! Come back anytime you need help. 🩸❤️",

                "👋 Take care! Thank you for using LifeLine. If you ever need information about blood donation, hospitals, or emergencies, I'm always here. Stay safe! 🙏",

                "👋 See you later! Don't forget to check our Donors page if you want to register as a donor. Together we can make sure no one dies due to blood shortage! 💪"
        };
        return getUniqueResponse("bye", responses);
    }

    private String getDefaultResponse() {
        String[] responses = {
                "💡 I'm your LifeLine assistant! I specialize in:\n\n🩸 Blood donation information\n🏥 Hospital locations (Sylhet/Dhaka)\n🚑 Emergency numbers (999, 100, 101, 102)\n💊 Medicine information\n\nWhat specific information do you need?",

                "💡 That's an interesting question! To help you better:\n\n• For emergencies: Call 999\n• For blood donation: Check Donors page\n• For hospitals: Check Urgent page\n• For medicines: Check Pharma page\n\nWhat would you like to know about?",

                "💡 I understand you're asking something. I'm best at answering about:\n\n• Blood donation eligibility and process\n• Blood type compatibility\n• Emergency contact numbers\n• Hospital locations in Bangladesh\n• Medicine information\n\nCould you please rephrase your question? 🙏",

                "💡 Let me help! Here's what I can assist with:\n\n**Blood** 🩸 - Donation, eligibility, compatibility\n**Hospitals** 🏥 - Locations, contacts, services\n**Emergency** 🚑 - Numbers, ambulance, first aid\n**Medicine** 💊 - Info, prices, availability\n\nWhich category is your question about?"
        };
        return getUniqueResponse("default", responses);
    }

    // This method ensures we don't repeat the same response consecutively for same question type
    private String getUniqueResponse(String category, String[] responses) {
        Integer lastIndex = lastResponseIndex.get(category);
        int newIndex;

        if (lastIndex == null) {
            newIndex = random.nextInt(responses.length);
        } else {
            do {
                newIndex = random.nextInt(responses.length);
            } while (newIndex == lastIndex && responses.length > 1);
        }

        lastResponseIndex.put(category, newIndex);
        return responses[newIndex];
    }

    private void addBotMessage(String message) {
        ChatMessage botMsg = new ChatMessage(message, false, getCurrentTime());
        messageList.add(botMsg);
        chatAdapter.notifyItemInserted(messageList.size() - 1);
        rvChatMessages.scrollToPosition(messageList.size() - 1);
    }

    private String getCurrentTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("h:mm a", Locale.getDefault());
        return sdf.format(new Date());
    }

    // Chat Message Model
    private static class ChatMessage {
        String message;
        boolean isUser;
        String time;

        ChatMessage(String message, boolean isUser, String time) {
            this.message = message;
            this.isUser = isUser;
            this.time = time;
        }
    }

    // Chat Adapter
    private class ChatAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
        private static final int TYPE_USER = 1;
        private static final int TYPE_BOT = 2;

        private List<ChatMessage> messages;

        ChatAdapter(List<ChatMessage> messages) {
            this.messages = messages;
        }

        @Override
        public int getItemViewType(int position) {
            return messages.get(position).isUser ? TYPE_USER : TYPE_BOT;
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            if (viewType == TYPE_USER) {
                View view = getLayoutInflater().inflate(R.layout.item_chat_user, parent, false);
                return new UserViewHolder(view);
            } else {
                View view = getLayoutInflater().inflate(R.layout.item_chat_bot, parent, false);
                return new BotViewHolder(view);
            }
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            ChatMessage msg = messages.get(position);
            if (holder instanceof UserViewHolder) {
                ((UserViewHolder) holder).tvMessage.setText(msg.message);
                ((UserViewHolder) holder).tvTime.setText(msg.time);
            } else if (holder instanceof BotViewHolder) {
                ((BotViewHolder) holder).tvMessage.setText(msg.message);
                ((BotViewHolder) holder).tvTime.setText(msg.time);
            }
        }

        @Override
        public int getItemCount() {
            return messages.size();
        }

        class UserViewHolder extends RecyclerView.ViewHolder {
            TextView tvMessage, tvTime;
            UserViewHolder(View itemView) {
                super(itemView);
                tvMessage = itemView.findViewById(R.id.tvMessage);
                tvTime = itemView.findViewById(R.id.tvTime);
            }
        }

        class BotViewHolder extends RecyclerView.ViewHolder {
            TextView tvMessage, tvTime;
            BotViewHolder(View itemView) {
                super(itemView);
                tvMessage = itemView.findViewById(R.id.tvMessage);
                tvTime = itemView.findViewById(R.id.tvTime);
            }
        }
    }
}