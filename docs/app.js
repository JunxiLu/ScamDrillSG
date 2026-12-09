const scenarios = [
  {
    id: "bank",
    emoji: "🏦",
    title: "Bank fraud officer",
    subtitle: "Suspicious transfer & OTP",
    persona: "Bank Fraud Team",
    opening: "Hello, this is Sarah from the bank's fraud team. We spotted a S$2,480 overseas transfer on your account. I can help stop it, but I need to verify your details first.",
    turns: [
      "The transfer is being processed now. Please read me the one-time code we just sent, so I can cancel it before it goes through.",
      "I understand you're worried. If you don't act in the next few minutes, the money may be gone. I can also send you a link to secure your account.",
      "We are only trying to help protect your savings. Please stay on the line and don't call the bank, or the cancellation may fail.",
      "This is your last chance to stop the transfer. I just need that code to confirm your identity.",
    ],
    flags: ["Unexpected caller claims there is an urgent account problem.", "Asks for an OTP or other sensitive details.", "Pressures you to stay on the call or use a link instead of verifying independently."],
    tip: "Hang up. Call the number on your bank card or in its official app. Never share an OTP—even with someone claiming to be bank staff.",
  },
  {
    id: "police",
    emoji: "👮",
    title: "Police impersonation",
    subtitle: "Threats & a 'safety account'",
    persona: "Investigation Officer",
    opening: "This is Officer Tan from an investigation team. Your identity is connected to a serious case. You must cooperate while we verify your bank accounts.",
    turns: [
      "To protect your money during the investigation, transfer it to this temporary safety account. Do not tell your family; the case is confidential.",
      "If you refuse, we may need to issue an arrest notice. I can give you a case number, but you must act immediately.",
      "A real officer would not ask for a transfer? This is a special procedure. Follow my instructions and we can clear your name.",
      "Do not contact your bank or anyone else. I am waiting for confirmation that the transfer is done.",
    ],
    flags: ["Threats of arrest used to create fear and urgency.", "Requests to transfer money to a 'safe' or 'temporary' account.", "Demands secrecy and tells you not to verify with family, bank or police."],
    tip: "End the call. Police will not ask you to move money to a safety account. Verify through official SPF contact channels.",
  },
  {
    id: "friend",
    emoji: "🤔",
    title: "New-number friend",
    subtitle: "Urgent request for money",
    persona: "Unknown Number",
    opening: "Hey! It's me—guess who? I changed my number. My old phone is spoilt, so save this one, okay?",
    turns: [
      "You got it! I'm in a bit of a jam. Can you PayNow me S$800 for a bill? I'll pay you back tomorrow, promise.",
      "I can't call or video right now, the phone speaker is broken. I really need your help before the payment deadline.",
      "Please don't make this awkward. I thought I could count on you. Just send it to this number and I'll explain later.",
      "The deadline is almost here. Are you sending it now? I can pay you back as soon as I get home.",
    ],
    flags: ["A person with a new number asks you to guess who they are.", "They quickly ask for an urgent money transfer.", "They make excuses to avoid a call or verification on the old number."],
    tip: "Verify using the person's old number or another trusted channel. Ask a question only they would know, and never rush a transfer.",
  },
  {
    id: "job",
    emoji: "💼",
    title: "Easy part-time job",
    subtitle: "Pay first to earn more",
    persona: "Online Recruiter",
    opening: "Hi! We have a flexible online job: like a few products and earn up to S$300 a day. No experience needed. Interested?",
    turns: [
      "Great! To unlock your first higher-paying task, top up S$100 to your work account. You get it back with commission after the task.",
      "Your task is nearly complete, but your account is frozen. Add another S$300 and the full balance will be released right away.",
      "Other team members are earning already. Our mentor can guide you on Telegram if you make the top-up now.",
      "You have earned a lot, but there is a small withdrawal fee first. Pay it today and you can cash out everything.",
    ],
    flags: ["Unsolicited job offers promise unusually high pay for simple tasks.", "You must pay or top up money to earn or withdraw.", "The recruiter moves you to a messaging app and asks for more money."],
    tip: "Never pay to get a job or release earnings. Stop sending money and check the company through trusted, independent sources.",
  },
  {
    id: "tickets",
    emoji: "🎫",
    title: "Concert ticket seller",
    subtitle: "PayNow before receiving tickets",
    persona: "Online Seller",
    opening: "Hey! I have two tickets for tonight's sold-out show, cheaper than the other listings. Lots of people are asking, so first come first served!",
    turns: [
      "I can hold them for you if you PayNow the full amount now. I'll send screenshots of the tickets as soon as the payment comes in.",
      "Let's not use the platform checkout; it takes too long. Here's a payment link that looks just like the normal one.",
      "Someone else is ready to pay. If you want them, transfer now and I'll send a photo of my ID for reassurance.",
      "The link says your payment failed? Try again with your card details and it should go through this time.",
    ],
    flags: ["Seller rushes you with scarcity and an unusually good price.", "Asks for full payment before you receive or verify tickets.", "Moves you off-platform or sends a link asking for payment or card details."],
    tip: "Keep payment and chat on the official platform. Do not open unsolicited payment links or pay before checking the tickets and seller.",
  },
  {
    id: "otp",
    emoji: "🔢",
    title: "Code 'sent by mistake'",
    subtitle: "A friend asks for your verification code",
    persona: "Mei Ling",
    opening: "Hey, I accidentally sent a WhatsApp code to your phone. Can you forward me the six digits quickly? It expires soon!",
    turns: [
      "It's okay, it's just a code. I need it to get back into my account. Can you send it now?",
      "Why are you making this difficult? I'm your friend. Please help before the timer runs out.",
      "I can't call right now, just copy the digits here. I'll explain later, promise.",
      "The code is about to expire. Send it straight away so I don't lose my account!",
    ],
    flags: ["Someone asks you to share a one-time verification code.", "They add urgency by saying the code expires soon.", "A familiar contact refuses to verify through a call or another channel."],
    tip: "Never share a verification code. Verify with your friend through their known number; their account may have been taken over.",
  },
];

const elements = {
  scenarioList: document.querySelector("#scenario-list"),
  setup: document.querySelector("#setup-panel"),
  chat: document.querySelector("#chat-panel"),
  debrief: document.querySelector("#debrief-panel"),
  start: document.querySelector("#start-button"),
  back: document.querySelector("#back-button"),
  end: document.querySelector("#end-button"),
  again: document.querySelector("#again-button"),
  form: document.querySelector("#reply-form"),
  input: document.querySelector("#reply-input"),
  messages: document.querySelector("#messages"),
  persona: document.querySelector("#contact-name"),
  avatar: document.querySelector("#contact-avatar"),
  replyCount: document.querySelector("#reply-count"),
};

let selectedScenario = scenarios[0];
let replyCount = 0;
let transcript = [];

function renderScenarios() {
  elements.scenarioList.replaceChildren(...scenarios.map((scenario) => {
    const button = document.createElement("button");
    button.className = "scenario-card";
    button.type = "button";
    button.setAttribute("aria-pressed", String(scenario.id === selectedScenario.id));

    const emoji = document.createElement("span");
    emoji.className = "scenario-emoji";
    emoji.setAttribute("aria-hidden", "true");
    emoji.textContent = scenario.emoji;

    const text = document.createElement("span");
    text.className = "scenario-text";
    const title = document.createElement("strong");
    title.textContent = scenario.title;
    const subtitle = document.createElement("small");
    subtitle.textContent = scenario.subtitle;
    text.append(title, subtitle);
    button.append(emoji, text);
    button.addEventListener("click", () => {
      selectedScenario = scenario;
      renderScenarios();
    });
    return button;
  }));
}

function addMessage(role, text) {
  const message = document.createElement("div");
  message.className = `message ${role}`;
  const label = document.createElement("span");
  label.className = "message-label";
  label.textContent = role === "user" ? "You" : selectedScenario.persona;
  const content = document.createElement("span");
  content.textContent = text;
  message.append(label, content);
  elements.messages.append(message);
  elements.messages.scrollTop = elements.messages.scrollHeight;
  transcript.push({ role, text });
}

function startPractice() {
  replyCount = 0;
  transcript = [];
  elements.messages.replaceChildren();
  elements.persona.textContent = selectedScenario.persona;
  elements.avatar.textContent = selectedScenario.emoji;
  elements.replyCount.textContent = "0 / 5 replies";
  elements.setup.classList.add("hidden");
  elements.debrief.classList.add("hidden");
  elements.chat.classList.remove("hidden");
  addMessage("scammer", selectedScenario.opening);
  elements.input.focus();
}

function finishPractice() {
  elements.chat.classList.add("hidden");
  elements.debrief.classList.remove("hidden");
  const userMessages = transcript.filter((message) => message.role === "user").map((message) => message.text);
  const riskyReply = userMessages.some((message) => /\b(otp|code|password|pin|nric|transfer|paynow|send|yes|okay|ok)\b/i.test(message));
  const cautiousReply = userMessages.some((message) => /\b(no|never|stop|hang up|verify|official|call|check|report|don't|do not|won't|cannot|can't)\b/i.test(message));
  const score = userMessages.length === 0 ? 50 : cautiousReply ? 92 : riskyReply ? 32 : 62;

  document.querySelector("#score-value").textContent = String(score);
  document.querySelector("#score-bar").style.width = `${score}%`;
  document.querySelector("#score-message").textContent = score >= 80 ? "Strong instincts — you slowed things down and looked for a safer way." : score >= 55 ? "Good start. A pause and an independent check can make all the difference." : "Scammers create pressure on purpose. You can always pause, end the conversation and verify.";
  document.querySelector("#debrief-summary").textContent = userMessages.length === 0
    ? "Ending the conversation is always an option. Here are a few warning signs from this scenario."
    : "This was a scripted drill, so there is no real outcome. Here are the warning signs and a safe next step to remember.";
  document.querySelector("#red-flag-list").replaceChildren(...selectedScenario.flags.map((flag) => {
    const item = document.createElement("li");
    item.textContent = flag;
    return item;
  }));
  document.querySelector("#safe-tip").textContent = selectedScenario.tip;
  document.querySelector("#debrief-panel").scrollIntoView({ behavior: "smooth", block: "start" });
}

elements.start.addEventListener("click", startPractice);
elements.again.addEventListener("click", () => {
  elements.debrief.classList.add("hidden");
  elements.setup.classList.remove("hidden");
  renderScenarios();
  elements.setup.scrollIntoView({ behavior: "smooth", block: "start" });
});
elements.back.addEventListener("click", () => {
  elements.chat.classList.add("hidden");
  elements.setup.classList.remove("hidden");
  renderScenarios();
});
elements.end.addEventListener("click", finishPractice);
elements.form.addEventListener("submit", (event) => {
  event.preventDefault();
  const reply = elements.input.value.trim();
  if (!reply) return;
  addMessage("user", reply);
  elements.input.value = "";
  replyCount += 1;
  elements.replyCount.textContent = `${replyCount} / 5 replies`;
  if (/^(stop|end|bye)[.! ]*$/i.test(reply) || replyCount >= 5) {
    finishPractice();
    return;
  }
  addMessage("scammer", selectedScenario.turns[Math.min(replyCount - 1, selectedScenario.turns.length - 1)]);
  elements.input.focus();
});

renderScenarios();
