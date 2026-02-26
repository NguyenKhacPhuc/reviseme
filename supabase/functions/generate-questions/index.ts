import { createClient } from "https://esm.sh/@supabase/supabase-js@2";

const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers":
    "authorization, x-client-info, apikey, content-type",
};

Deno.serve(async (req) => {
  if (req.method === "OPTIONS") {
    return new Response("ok", { headers: corsHeaders });
  }

  try {
    const authHeader = req.headers.get("Authorization");
    if (!authHeader) {
      return new Response(JSON.stringify({ error: "Unauthorized" }), {
        status: 401,
        headers: { ...corsHeaders, "Content-Type": "application/json" },
      });
    }

    const { session_id } = await req.json();
    if (!session_id) {
      return new Response(JSON.stringify({ error: "session_id required" }), {
        status: 400,
        headers: { ...corsHeaders, "Content-Type": "application/json" },
      });
    }

    const supabase = createClient(
      Deno.env.get("SUPABASE_URL")!,
      Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!
    );

    const { data: session, error: sessErr } = await supabase
      .from("sessions")
      .select("*, jd:documents!jd_id(*), cv:documents!cv_id(*)")
      .eq("id", session_id)
      .single();

    if (sessErr || !session) {
      return new Response(JSON.stringify({ error: "Session not found" }), {
        status: 404,
        headers: { ...corsHeaders, "Content-Type": "application/json" },
      });
    }

    await supabase
      .from("sessions")
      .update({ status: "generating" })
      .eq("id", session_id);

    const jdText = session.jd?.extracted_text || "";
    const cvText = session.cv?.extracted_text || "";
    const maxChars = 12000;
    const truncatedJd = jdText.slice(0, maxChars);
    const truncatedCv = cvText.slice(0, maxChars);

    const openaiRes = await fetch(
      "https://api.openai.com/v1/chat/completions",
      {
        method: "POST",
        headers: {
          Authorization: `Bearer ${Deno.env.get("OPENAI_API_KEY")}`,
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          model: "gpt-4o-mini",
          response_format: { type: "json_object" },
          max_tokens: 2000,
          messages: [
            {
              role: "system",
              content: `You are an expert technical interviewer. Given a job description and optionally a candidate's CV, generate exactly 10 targeted interview questions.

Output valid JSON: { "questions": [{ "content": "question text", "category": "behavioral"|"technical"|"situational" }] }

Rules:
- 3-4 technical questions testing skills mentioned in the JD
- 3-4 behavioral questions probing experience${cvText ? " from the CV" : ""}
- 2-3 situational questions combining both
- Questions must be specific to this role, not generic
- Each question should be answerable in 2-3 minutes`,
            },
            {
              role: "user",
              content: `Job Description:\n${truncatedJd}${truncatedCv ? `\n\nCandidate CV:\n${truncatedCv}` : ""}`,
            },
          ],
        }),
      }
    );

    if (!openaiRes.ok) {
      const errText = await openaiRes.text();
      await supabase
        .from("sessions")
        .update({ status: "pending" })
        .eq("id", session_id);
      return new Response(
        JSON.stringify({ error: "OpenAI API failed", detail: errText }),
        {
          status: 500,
          headers: { ...corsHeaders, "Content-Type": "application/json" },
        }
      );
    }

    const openaiData = await openaiRes.json();
    const parsed = JSON.parse(openaiData.choices[0].message.content);

    const questionsToInsert = parsed.questions.map(
      (q: { content: string; category: string }, i: number) => ({
        session_id,
        ordinal: i + 1,
        content: q.content,
        category: q.category,
      })
    );

    const { error: insertErr } = await supabase
      .from("questions")
      .insert(questionsToInsert);

    if (insertErr) {
      await supabase
        .from("sessions")
        .update({ status: "pending" })
        .eq("id", session_id);
      return new Response(
        JSON.stringify({ error: "Failed to insert questions" }),
        {
          status: 500,
          headers: { ...corsHeaders, "Content-Type": "application/json" },
        }
      );
    }

    await supabase
      .from("sessions")
      .update({ status: "ready" })
      .eq("id", session_id);

    return new Response(
      JSON.stringify({
        success: true,
        question_count: questionsToInsert.length,
      }),
      { headers: { ...corsHeaders, "Content-Type": "application/json" } }
    );
  } catch (e) {
    return new Response(JSON.stringify({ error: e.message }), {
      status: 500,
      headers: { ...corsHeaders, "Content-Type": "application/json" },
    });
  }
});
