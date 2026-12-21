/// Calls patched [completeRedirect] in web/msalv2_goprepared.js.
library gp_msauth;

import 'dart:async';
import 'dart:js_interop';

@JS('aadOauth.completeRedirect')
external void jsCompleteRedirect(
  JSFunction onSuccess,
  JSFunction onError,
);

Future<void> completeMicrosoftOAuthRedirectJs() {
  final completer = Completer<void>();
  jsCompleteRedirect(
    ((JSAny? _) {
      if (!completer.isCompleted) completer.complete();
    }).toJS,
    ((JSAny? error) {
      if (!completer.isCompleted) {
        completer.completeError(error ?? 'Microsoft sign-in could not be completed.');
      }
    }).toJS,
  );
  return completer.future;
}
