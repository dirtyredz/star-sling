const limit = 1024;
export async function jsonBody(request: Request) {
  if (
    request.headers.get("Content-Type")?.split(";")[0].trim().toLowerCase() !==
    "application/json"
  )
    return 415;
  const reader = request.body?.getReader();
  if (!reader) return 400;
  const bytes = new Uint8Array(limit);
  let used = 0;
  try {
    while (true) {
      const { done, value } = await reader.read();
      if (done) break;
      if (used + value.length > limit) {
        await reader.cancel();
        return 413;
      }
      bytes.set(value, used);
      used += value.length;
    }
    const data = JSON.parse(
      new TextDecoder("utf-8", { fatal: true, ignoreBOM: false }).decode(
        bytes.subarray(0, used),
      ),
    );
    return data && typeof data === "object" && !Array.isArray(data)
      ? (data as Record<string, unknown>)
      : 400;
  } catch {
    return 400;
  }
}
