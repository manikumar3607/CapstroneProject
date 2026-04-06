import { Component, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ChatService } from '../../../../core/services/chat.service';

@Component({
  selector: 'app-insure-gpt',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="fixed bottom-6 right-6 z-50 flex flex-col items-end">
      <!-- Chat Window -->
      <div *ngIf="isOpen()" 
           class="mb-4 w-[calc(100vw-3rem)] md:w-96 max-h-[500px] bg-cream border border-creamDark rounded-2xl shadow-2xl flex flex-col overflow-hidden transition-all duration-300">
          
          <!-- Header -->
          <div class="bg-wine p-4 flex justify-between items-center shadow-lg">
            <div class="flex items-center gap-2">
              <div class="w-8 h-8 rounded-full bg-white/20 flex items-center justify-center">
                <span class="text-white text-xs">🚀</span>
              </div>
              <span class="font-bold text-white tracking-wide">InsureGPT </span>
            </div>
            <button (click)="toggleChat()" class="text-white/70 hover:text-white transition-colors">
              ✕
            </button>
          </div>

          <!-- Messages -->
          <div id="chat-messages" class="flex-1 p-4 overflow-y-auto space-y-4 bg-cream/50 backdrop-blur-xl min-h-[300px] max-h-[350px]">
            <div *ngFor="let msg of messages()" class="flex" [ngClass]="msg.role === 'user' ? 'justify-end' : 'justify-start'">
              <div class="max-w-[85%] p-3 rounded-2xl text-sm" 
                   [ngClass]="msg.role === 'user' ? 'bg-wine text-white rounded-tr-none' : 'bg-white text-wineDark font-medium border border-creamDark rounded-tl-none shadow-sm'">
                {{ msg.content }}
              </div>
            </div>
            
            <div *ngIf="isLoading()" class="flex justify-start">
              <div class="bg-white p-3 rounded-2xl rounded-tl-none border border-creamDark shadow-sm">
                <div class="flex gap-1">
                  <div class="w-2 h-2 bg-wine/60 rounded-full animate-bounce"></div>
                  <div class="w-2 h-2 bg-wine/60 rounded-full animate-bounce" style="animation-delay: 0.2s"></div>
                  <div class="w-2 h-2 bg-wine/60 rounded-full animate-bounce" style="animation-delay: 0.4s"></div>
                </div>
              </div>
            </div>
          </div>

          <!-- Input Area -->
          <div class="p-4 bg-white/80 border-t border-creamDark">
            <div class="flex gap-2">
              <input 
                type="text" 
                [ngModel]="query()"
                (ngModelChange)="query.set($event)"
                (keyup.enter)="sendMessage()"
                placeholder="Ask me anything..." 
                class="flex-1 bg-cream border border-creamDark rounded-xl px-4 py-2 text-sm text-wineDark focus:border-wine focus:ring-1 focus:ring-wine/30 placeholder-warmGray/50 outline-none transition-all"
              >
              <button 
                (click)="sendMessage()" 
                [disabled]="isLoading() || !query().trim()"
                class="bg-wine hover:bg-wineDark disabled:opacity-50 disabled:cursor-not-allowed text-white w-10 h-10 rounded-xl flex items-center justify-center transition-all shadow-md"
              >
                ➤
              </button>
            </div>
          </div>
      </div>

      <!-- Toggle Button -->
      <button 
        (click)="toggleChat()"
        class="w-16 h-16 rounded-full bg-wine hover:bg-wineDark text-white flex items-center justify-center shadow-[0_4px_20px_rgba(124,45,62,0.4)] transition-all hover:scale-110 active:scale-95 group relative border-2 border-white"
      >
        <span class="text-2xl relative z-10">{{ isOpen() ? '✕' : '💬' }}</span>
        <div *ngIf="!isOpen()" class="absolute -top-1 -right-1 flex h-4 w-4">
            <span class="animate-ping absolute inline-flex h-full w-full rounded-full bg-wine/70 opacity-75"></span>
            <span class="relative inline-flex rounded-full h-4 w-4 bg-wine"></span>
        </div>
      </button>
    </div>
  `,
  styles: [`
    #chat-messages::-webkit-scrollbar {
      width: 4px;
    }
    #chat-messages::-webkit-scrollbar-thumb {
      background: rgba(124, 45, 62, 0.2);
      border-radius: 10px;
    }
    #chat-messages::-webkit-scrollbar-thumb:hover {
      background: rgba(124, 45, 62, 0.4);
    }
  `]
})
export class InsureGptComponent {
  isOpen = signal(false);
  query = signal('');
  messages = signal<{ role: 'user' | 'assistant', content: string }[]>([
    { role: 'assistant', content: 'Hello! I am InsureGPT. I am ready to answer complex questions about your aviation policies using Grok reasoning. How can I help?' }
  ]);
  isLoading = signal(false);

  constructor(private chatService: ChatService) { }

  toggleChat() {
    this.isOpen.update(v => !v);
  }

  sendMessage() {
    const q = this.query().trim();
    if (!q || this.isLoading()) return;

    this.messages.update(msgs => [...msgs, { role: 'user', content: q }]);
    this.query.set('');
    this.isLoading.set(true);

    this.chatService.ask(q).subscribe({
      next: (res: { response: string }) => {
        this.messages.update(msgs => [...msgs, { role: 'assistant', content: res.response }]);
        this.isLoading.set(false);
        this.scrollToBottom();
      },
      error: (err: any) => {
        this.messages.update(msgs => [...msgs, { role: 'assistant', content: 'Connection error. My Grok brain is currently offline. Please try again later.' }]);
        this.isLoading.set(false);
        this.scrollToBottom();
      }
    });
  }

  private scrollToBottom() {
    setTimeout(() => {
      const container = document.getElementById('chat-messages');
      if (container) {
        container.scrollTop = container.scrollHeight;
      }
    }, 100);
  }
}
