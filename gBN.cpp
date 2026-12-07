
#include <iostream>
#include <algorithm>
using namespace std;

int main() {
    int n, w, lost;

    cout << "Enter total number of frames: ";
    cin >> n;

    cout << "Enter window size: ";
    cin >> w;

    cout << "Enter frame number to simulate loss (0 for none): ";
    cin >> lost;

    if (n <= 0 || w <= 0 || w > n ||
        lost < 0 || lost > n) {
        cout << "Invalid input!";
        return 0;
    }

    int base = 1;
    bool lossSimulated = false;

    cout << "\n--- GO-BACK-N ARQ ---\n";

    while (base <= n) {
        int end = min(base + w - 1, n);
        int lostFrame = -1;

        cout << "\nSender window: " << base
             << " to " << end << "\n";

        // Transmit all frames in current window
        for (int i = base; i <= end; i++) {
            cout << "Sending Frame " << i << "\n";

            if (i == lost && !lossSimulated) {
                cout << "Frame " << i
                     << " LOST during transmission!\n";
                lossSimulated = true;
                lostFrame = i;
                break;
            }

            if (lostFrame != -1) {
                cout << "Frame " << i
                     << " discarded by receiver.\n";
            }
            else {
                cout << "Receiver ACK: " << i + 1 << "\n";
            }
        }

        // Go back and retransmit from lost frame
        if (lostFrame != -1) {
            cout << "\nTIMEOUT! Go back to Frame "
                 << lostFrame << "\n";

            for (int i = lostFrame; i <= end; i++) {
                cout << "Retransmitting Frame "
                     << i << "\n";
                cout << "Receiver ACK: "
                     << i + 1 << "\n";
            }
        }

        // Slide sender window
        base = end + 1;
        cout << "Window slides forward.\n";
    }

    cout << "\nAll frames transmitted successfully!\n";

    return 0;
}
