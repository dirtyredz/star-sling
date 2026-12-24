export async function authorized(request: Request, key: string) {
  const supplied = request.headers.get("Authorization");
  if (!supplied || supplied.length > 512) return false;
  const digest = (text: string) =>
    crypto.subtle.digest("SHA-256", new TextEncoder().encode(text));
  const [a, b] = await Promise.all([digest(supplied), digest("Bearer " + key)]);
  const actual = new Uint8Array(a);
  const expected = new Uint8Array(b);
  let diff = 0;
  for (let i = 0; i < actual.length; i++) diff |= actual[i] ^ expected[i];
  return diff === 0;
}
