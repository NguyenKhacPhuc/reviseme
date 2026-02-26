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

    const { answer_id } = await req.json();
    if (!answer_id) {
      return new Response(JSON.stringify({ error: "answer_id required" }), {
        status: 400,
        headers: { ...corsHeaders, "Content-Type": "application/json" },
      });
    }

    const supabase = createClient(
      Deno.env.get("SUPABASE_URL")!,
      Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!
    );

    const { data: answer, error: ansErr } = await supabase
      .from("answers")
      .select("*, question:questions(*)")
      .eq("id", answer_id)
      .single();

    if (ansErr || !answer) {
      return new Response(JSON.stringify({ error: "Answer not found" }), {
        status: 404,
        headers: { ...corsHeaders, "Content-Type": "application/json" },
      });
    }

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
          max_tokens: 500,
          messages: [
            {
              role: "system",
              content: `You are an interview coach. Evaluate the candidate's answer to the interview question.
Return JSON: { "score": <1-10>, "feedback": "<constructive feedback in 2-3 sentences. Start with what was good, then suggest improvements.>" }`,
            },
            {
              role: "user",
              content: `Question: ${answer.question.content}\n\nCandidate's Answer: ${answer.content}`,
            },
          ],
        }),
      }
    );

    if (!openaiRes.ok) {
      return new Response(JSON.stringify({ error: "OpenAI API failed" }), {
        status: 500,
        headers: { ...corsHeaders, "Content-Type": "application/json" },
      });
    }

    const openaiData = await openaiRes.json();
    const evaluation = JSON.parse(openaiData.choices[0].message.content);

    await supabase
      .from("answers")
      .update({ feedback: evaluation.feedback, score: evaluation.score })
      .eq("id", answer_id);

    return new Response(
      JSON.stringify({
        success: true,
        score: evaluation.score,
        feedback: evaluation.feedback,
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
